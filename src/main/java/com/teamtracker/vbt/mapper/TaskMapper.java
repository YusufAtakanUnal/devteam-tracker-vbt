package com.teamtracker.vbt.mapper;

import com.teamtracker.vbt.dto.request.TaskRequest;
import com.teamtracker.vbt.dto.response.TaskResponse;
import com.teamtracker.vbt.exception.NotFoundException;
import com.teamtracker.vbt.model.Tag;
import com.teamtracker.vbt.model.Task;
import com.teamtracker.vbt.repository.ProjectRepository;
import com.teamtracker.vbt.repository.TagRepository;
import com.teamtracker.vbt.repository.UserRepository;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class TaskMapper {

    // Id'leri gercek nesnelere cevirmek icin repository'ler enjekte edilir
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final TagRepository tagRepository;

    public TaskMapper(UserRepository userRepository,
                      ProjectRepository projectRepository,
                      TagRepository tagRepository) {
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
        this.tagRepository = tagRepository;
    }

    // TaskRequest -> Task (istemciden gelen id'lerden entity kurar)
    public Task toEntity(TaskRequest req) {
        Task task = new Task();
        task.setTitle(req.getTitle());
        task.setDescription(req.getDescription());
        // Tur belirtilmezse TASK varsayilir
        task.setType(req.getType() != null ? req.getType() : com.teamtracker.vbt.model.TaskType.TASK);
        task.setSection(req.getSection());
        task.setPriority(req.getPriority());
        task.setStartDate(req.getStartDate());
        task.setEndDate(req.getEndDate());
        task.setDueDate(req.getDueDate());

        if (req.getAssigneeId() != null) {
            task.setAssignee(userRepository.findById(req.getAssigneeId())
                    .orElseThrow(() -> new NotFoundException("User not found: " + req.getAssigneeId())));
        }
        if (req.getProjectId() != null) {
            task.setProject(projectRepository.findById(req.getProjectId())
                    .orElseThrow(() -> new NotFoundException("Project not found: " + req.getProjectId())));
        }
        if (req.getTagIds() != null && !req.getTagIds().isEmpty()) {
            List<Tag> tags = tagRepository.findAllById(req.getTagIds());
            task.setTags(new HashSet<>(tags));
        }
        return task;
    }

    // Task -> TaskResponse (iliskileri duzlestirerek Builder ile kurar)
    public TaskResponse toResponse(Task task) {
        return TaskResponse.builder()
                .id(task.getId())
                .title(task.getTitle())
                .type(task.getType())
                .status(task.getStatus())
                .section(task.getSection())
                .priority(task.getPriority())
                .assigneeId(task.getAssignee() != null ? task.getAssignee().getId() : null)
                .assigneeName(task.getAssignee() != null ? task.getAssignee().getName() : null)
                .projectName(task.getProject() != null ? task.getProject().getName() : null)
                .tagNames(task.getTags() == null ? List.of()
                        : task.getTags().stream().map(Tag::getName).toList())
                .commentCount(task.getComments() == null ? 0 : task.getComments().size())
                .build();
    }
}
