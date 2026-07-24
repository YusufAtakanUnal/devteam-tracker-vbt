package com.teamtracker.vbt.service;

import com.teamtracker.vbt.exception.BadRequestException;
import com.teamtracker.vbt.exception.NotFoundException;
import com.teamtracker.vbt.model.ActivityType;
import com.teamtracker.vbt.model.Comment;
import com.teamtracker.vbt.model.Role;
import com.teamtracker.vbt.model.Section;
import com.teamtracker.vbt.model.Task;
import com.teamtracker.vbt.model.TaskStatus;
import com.teamtracker.vbt.model.TaskType;
import com.teamtracker.vbt.model.User;
import com.teamtracker.vbt.model.WorkLog;
import com.teamtracker.vbt.model.Priority;
import com.teamtracker.vbt.repository.CommentRepository;
import com.teamtracker.vbt.repository.TaskRepository;
import com.teamtracker.vbt.repository.UserRepository;
import com.teamtracker.vbt.repository.WorkLogRepository;
import com.teamtracker.vbt.specification.TaskSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final WorkLogRepository workLogRepository;
    private final CommentRepository commentRepository;
    private final ActivityLogService activityLogService;
    private final AttachmentService attachmentService;

    public TaskService(TaskRepository taskRepository,
                       UserRepository userRepository,
                       WorkLogRepository workLogRepository,
                       CommentRepository commentRepository,
                       ActivityLogService activityLogService,
                       AttachmentService attachmentService) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.workLogRepository = workLogRepository;
        this.commentRepository = commentRepository;
        this.activityLogService = activityLogService;
        this.attachmentService = attachmentService;
    }

    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    public Task getTaskById(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Task not found: " + id));
    }

    // Sayfalama + dinamik filtreleme (kriterler Specification ile and'lenir)
    public Page<Task> search(TaskType type, Section section, TaskStatus status, Priority priority,
                             String tag, Long assigneeId,
                             LocalDate startDate, LocalDate endDate,
                             Pageable pageable) {
        Specification<Task> spec = Specification
                .where(TaskSpecification.hasType(type))
                .and(TaskSpecification.hasSection(section))
                .and(TaskSpecification.hasStatus(status))
                .and(TaskSpecification.hasPriority(priority))
                .and(TaskSpecification.hasTag(tag))
                .and(TaskSpecification.assignedTo(assigneeId))
                .and(TaskSpecification.betweenDates(startDate, endDate));
        return taskRepository.findAll(spec, pageable);
    }

    // KURAL 3: Gorev olusturmayi yalnizca ANALYST rolu yapabilir
    public Task createTask(Task task, Long actorId) {
        User actor = userRepository.findById(actorId)
                .orElseThrow(() -> new NotFoundException("Actor user not found: " + actorId));
        if (actor.getRole() != Role.ANALYST) {
            throw new BadRequestException("Sadece ANALYST rolu gorev olusturabilir");
        }
        // Yeni gorev ilk asamada baslar
        if (task.getStatus() == null) {
            task.setStatus(TaskStatus.ANALYSIS_BACKLOG);
        }
        // Ilk asama ANALYST gerektirir: baslangic atanani varsa rolu uygun olmali
        java.util.Set<Role> eligible = eligibleRoles(task.getStatus());
        if (task.getAssignee() != null && !eligible.isEmpty() && !eligible.contains(task.getAssignee().getRole())) {
            throw new BadRequestException(
                    "Gorevin ilk asamasi (" + task.getStatus() + ") su rolleri gerektirir: " + eligible
                            + ", secilen: " + task.getAssignee().getRole());
        }
        Task saved = taskRepository.save(task);
        String label = saved.getType() == TaskType.BUG ? "Bug" : "Gorev";
        activityLogService.record(saved, actor, ActivityType.TASK_CREATED,
                label + " olusturuldu: " + saved.getTitle());
        return saved;
    }

    public Task updateTask(Long id, Task task) {
        Task existing = getTaskById(id);
        existing.setTitle(task.getTitle());
        existing.setDescription(task.getDescription());
        if (task.getType() != null) {
            existing.setType(task.getType());
        }
        existing.setSection(task.getSection());
        existing.setPriority(task.getPriority());
        existing.setStartDate(task.getStartDate());
        existing.setEndDate(task.getEndDate());
        existing.setDueDate(task.getDueDate());
        existing.setAssignee(task.getAssignee());
        existing.setProject(task.getProject());
        return taskRepository.save(existing);
    }

    // Gorevi silerken once ona bagli kayitlari temizle (yoksa FK kisiti engeller).
    // Sira onemli: once ekler (yoruma/goreve bagli), sonra aktivite loglari,
    // en son gorev (yorumlar cascade ile gorevle birlikte silinir).
    @org.springframework.transaction.annotation.Transactional
    public void deleteTask(Long id) {
        getTaskById(id); // yoksa 404
        attachmentService.deleteByTask(id);
        activityLogService.deleteByTask(id);
        taskRepository.deleteById(id);
    }

    // KURAL 1: Faz gecisi - gorevi siradaki asamaya alir (soldan saga)
    // KURAL 2: Ayni zamanda calisma gunu kaydini olusturur
    // assigneeId verilirse gorev o kullaniciya atanir (rastgele degil, secilerek).
    // Verilmezse yeni asamanin rolune gore otomatik atama yapilir (geriye donuk uyumluluk).
    // note verilirse devir notu olarak bir yorum kaydedilir (yazar: islemi yapan / actor).
    public Task advanceTask(Long id, Long assigneeId, String note, User actor) {
        Task task = getTaskById(id);
        TaskStatus current = task.getStatus();

        // Devir notunun yazari: ilerletmeden ONCEKI atanan (görevi yapan kisi).
        // Atanan yoksa islemi yapana (actor) düser.
        User doer = task.getAssignee();

        TaskStatus next;
        if (current == null || current == TaskStatus.PHASE) {
            next = TaskStatus.ANALYSIS_BACKLOG;
        } else if (current == TaskStatus.TEST_COMPLETED) {
            throw new BadRequestException("Gorev zaten son asamada (TEST_COMPLETED)");
        } else {
            next = TaskStatus.values()[current.ordinal() + 1];
        }

        task.setStatus(next);

        java.util.Set<Role> eligible = eligibleRoles(next);
        if (assigneeId != null) {
            // Kullanicinin sectigi kisiye ata; rolu bu asamanin uygun rollerinden biri olmali
            User user = userRepository.findById(assigneeId)
                    .orElseThrow(() -> new NotFoundException("Atanacak kullanici bulunamadi: " + assigneeId));
            if (!eligible.isEmpty() && !eligible.contains(user.getRole())) {
                throw new BadRequestException(
                        "Secilen kullanicinin rolu bu asama icin uygun degil. Uygun roller: " + eligible
                                + ", secilen: " + user.getRole());
            }
            task.setAssignee(user);
        } else if (!eligible.isEmpty()) {
            // Secim yapilmadi: mevcut atanan uygunsa kalir. Degilse uygun rollerden biri bulunmali.
            // Uygun rolde hic kullanici yoksa gorev ILERLETILEMEZ (sessizce atanmadan gecmez).
            if (task.getAssignee() == null || !eligible.contains(task.getAssignee().getRole())) {
                User auto = userRepository.findFirstByRoleIn(eligible)
                        .orElseThrow(() -> new BadRequestException(
                                "Bu asama (" + next + ") su rollerden birini gerektiriyor: " + eligible
                                        + ", ancak uygun rolde kullanici yok; gorev ilerletilemez"));
                task.setAssignee(auto);
            }
        }

        Task saved = taskRepository.save(task);

        // Olay kaydi: faz gecisi (ve varsa yeni atama)
        activityLogService.record(saved, actor, ActivityType.TASK_ADVANCED,
                saved.getTitle() + " -> " + next + " fazina gecti");
        if (saved.getAssignee() != null) {
            activityLogService.record(saved, actor, ActivityType.TASK_ASSIGNED,
                    saved.getTitle() + " -> " + saved.getAssignee().getName() + " kisisine atandi");
        }

        // Devir notu: ilerletirken "ne yapildi / sıradakine ne lazim" yorum olarak eklenir.
        // Yazari, bu asamayi yapan kisidir (ilerletmeden onceki atanan); yoksa actor.
        if (note != null && !note.isBlank()) {
            Comment handoff = new Comment();
            handoff.setContent(note.trim());
            handoff.setAuthor(doer != null ? doer : actor);
            handoff.setTask(saved);
            handoff.setCreatedAt(LocalDateTime.now());
            commentRepository.save(handoff);
        }

        logWorkDay(saved);
        return saved;
    }

    // Tum gelistirici rolleri: gelistirme asamalarinda gorev bunlardan HERHANGI birine atanabilir
    // (yalnizca backend degil; frontend/devops/data da alabilir).
    private static final java.util.Set<Role> DEV_ROLES = java.util.EnumSet.of(
            Role.BACKEND_DEVELOPER, Role.FRONTEND_DEVELOPER, Role.DEVOPS_DEVELOPER, Role.DATA_DEVELOPER);

    // Asama -> o asamada gorevi alabilecek uygun roller (bos = atama gerekmiyor, or. PHASE)
    private java.util.Set<Role> eligibleRoles(TaskStatus status) {
        if (status == null) {
            return java.util.Set.of();
        }
        return switch (status) {
            case ANALYSIS_BACKLOG, DOC_PREPARATION, DOC_REVISION, COMPLETED_ANALYSIS -> java.util.Set.of(Role.ANALYST);
            case DEVELOPMENT_BACKLOG, IN_DEVELOPMENT, DEVELOPMENT_COMPLETED -> DEV_ROLES;
            case TEST_BACKLOG, IN_TEST, TEST_COMPLETED -> java.util.Set.of(Role.TESTER);
            default -> java.util.Set.of(); // PHASE
        };
    }

    // KURAL 2: (kullanici, proje, bugun) kaydi yoksa olustur; varsa tekrar olusturma
    private void logWorkDay(Task task) {
        if (task.getAssignee() == null || task.getProject() == null) {
            return;
        }
        LocalDate today = LocalDate.now();
        boolean exists = workLogRepository
                .findByUserAndProjectAndDate(task.getAssignee(), task.getProject(), today)
                .isPresent();
        if (!exists) {
            WorkLog log = new WorkLog();
            log.setUser(task.getAssignee());
            log.setProject(task.getProject());
            log.setDate(today);
            workLogRepository.save(log);
        }
    }
}
