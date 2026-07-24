package com.teamtracker.vbt.service;

import com.teamtracker.vbt.model.ActivityLog;
import com.teamtracker.vbt.model.ActivityType;
import com.teamtracker.vbt.model.Project;
import com.teamtracker.vbt.model.Task;
import com.teamtracker.vbt.model.User;
import com.teamtracker.vbt.repository.ActivityLogRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

// Olaylari kaydeder ve proje/gorev bazli okunmasini saglar.
@Service
public class ActivityLogService {

    private final ActivityLogRepository repository;

    public ActivityLogService(ActivityLogRepository repository) {
        this.repository = repository;
    }

    // Bir olayi kaydeder. Projesi olmayan gorevlerde de calisir (proje null olabilir).
    public void record(Task task, User actor, ActivityType type, String message) {
        Project project = task != null ? task.getProject() : null;
        ActivityLog log = new ActivityLog();
        log.setProject(project);
        log.setTask(task);
        log.setActor(actor);
        log.setType(type);
        log.setMessage(message);
        log.setCreatedAt(LocalDateTime.now());
        repository.save(log);
    }

    public List<ActivityLog> byProject(Long projectId) {
        return repository.findByProjectIdOrderByCreatedAtDesc(projectId);
    }

    public List<ActivityLog> byTask(Long taskId) {
        return repository.findByTaskIdOrderByCreatedAtAsc(taskId);
    }

    // Takvim: kullanicinin [start, end] gunleri arasindaki olaylari
    public List<ActivityLog> byActorBetween(Long actorId, java.time.LocalDate start, java.time.LocalDate end) {
        return repository.findByActorIdAndCreatedAtBetweenOrderByCreatedAtAsc(
                actorId, start.atStartOfDay(), end.plusDays(1).atStartOfDay());
    }

    // Bir goreve ait tum olay kayitlarini siler (gorev silinirken)
    public void deleteByTask(Long taskId) {
        repository.deleteByTaskId(taskId);
    }
}
