package com.teamtracker.vbt.mapper;

import com.teamtracker.vbt.dto.request.CommentRequest;
import com.teamtracker.vbt.dto.response.CommentResponse;
import com.teamtracker.vbt.exception.NotFoundException;
import com.teamtracker.vbt.model.Comment;
import com.teamtracker.vbt.repository.TaskRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class CommentMapper {

    private final TaskRepository taskRepository;

    public CommentMapper(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    // Yorumun yazari (author) burada set edilmez; controller giris yapan kullanicidan atar.
    public Comment toEntity(CommentRequest req) {
        Comment comment = new Comment();
        comment.setContent(req.getContent());
        comment.setCreatedAt(LocalDateTime.now());

        if (req.getTaskId() != null) {
            comment.setTask(taskRepository.findById(req.getTaskId())
                    .orElseThrow(() -> new NotFoundException("Task not found: " + req.getTaskId())));
        }
        return comment;
    }

    public CommentResponse toResponse(Comment comment) {
        return CommentResponse.builder()
                .id(comment.getId())
                .content(comment.getContent())
                .createdAt(comment.getCreatedAt())
                .authorName(comment.getAuthor() != null ? comment.getAuthor().getName() : null)
                .build();
    }
}
