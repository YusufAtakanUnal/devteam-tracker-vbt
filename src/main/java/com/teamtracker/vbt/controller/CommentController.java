package com.teamtracker.vbt.controller;

import com.teamtracker.vbt.dto.request.CommentRequest;
import com.teamtracker.vbt.dto.response.CommentResponse;
import com.teamtracker.vbt.mapper.CommentMapper;
import com.teamtracker.vbt.model.ActivityType;
import com.teamtracker.vbt.model.Comment;
import com.teamtracker.vbt.security.AppUserDetails;
import com.teamtracker.vbt.service.ActivityLogService;
import com.teamtracker.vbt.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Yorum uçları. Yorum eklenince ilgili göreve "yorum eklendi" olayı da kaydedilir.
// Yorumun yazarı her zaman giriş yapan kullanıcıdır (istekten alınmaz).
@RestController
@RequestMapping("/api/comments")
public class CommentController {

    private final CommentService commentService;
    private final CommentMapper commentMapper;
    private final ActivityLogService activityLogService;

    public CommentController(CommentService commentService, CommentMapper commentMapper,
                             ActivityLogService activityLogService) {
        this.commentService = commentService;
        this.commentMapper = commentMapper;
        this.activityLogService = activityLogService;
    }

    @GetMapping
    public List<CommentResponse> getAllComments() {
        return commentService.getAllComments().stream()
                .map(commentMapper::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public CommentResponse getCommentById(@PathVariable Long id) {
        return commentMapper.toResponse(commentService.getCommentById(id));
    }

    // Bir goreve ait yorumlar / devir notlari
    @GetMapping("/task/{taskId}")
    public List<CommentResponse> getCommentsByTask(@PathVariable Long taskId) {
        return commentService.getCommentsByTask(taskId).stream()
                .map(commentMapper::toResponse)
                .toList();
    }

    @PostMapping
    public CommentResponse createComment(@Valid @RequestBody CommentRequest request,
                                         @AuthenticationPrincipal AppUserDetails currentUser) {
        Comment comment = commentMapper.toEntity(request);
        // Yorumun yazari = giris yapan kullanici
        comment.setAuthor(currentUser.getUser());
        Comment saved = commentService.createComment(comment);
        activityLogService.record(saved.getTask(), currentUser.getUser(),
                ActivityType.COMMENT_ADDED, "Yorum eklendi");
        return commentMapper.toResponse(saved);
    }

    @PutMapping("/{id}")
    public CommentResponse updateComment(@PathVariable Long id, @Valid @RequestBody CommentRequest request) {
        Comment comment = commentMapper.toEntity(request);
        return commentMapper.toResponse(commentService.updateComment(id, comment));
    }

    @DeleteMapping("/{id}")
    public void deleteComment(@PathVariable Long id) {
        commentService.deleteComment(id);
    }
}
