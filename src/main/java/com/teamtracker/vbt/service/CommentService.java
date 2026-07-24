package com.teamtracker.vbt.service;

import com.teamtracker.vbt.exception.NotFoundException;
import com.teamtracker.vbt.model.Comment;
import com.teamtracker.vbt.repository.CommentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

// Yorum iş kuralları. Yorumlar hem serbest yorum hem de faz geçişindeki "devir notu" olabilir.
// Yorumun yazarı controller'da giriş yapan kullanıcıdan atanır.
@Service
public class CommentService {

    private final CommentRepository commentRepository;

    public CommentService(CommentRepository commentRepository) {
        this.commentRepository = commentRepository;
    }

    public List<Comment> getAllComments() {
        return commentRepository.findAll();
    }

    // Bir goreve ait yorumlar/devir notlari (eskiden yeniye)
    public List<Comment> getCommentsByTask(Long taskId) {
        return commentRepository.findByTaskId(taskId);
    }

    public Comment getCommentById(Long id) {
        return commentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Comment not found: " + id));
    }

    public Comment createComment(Comment comment) {
        return commentRepository.save(comment);
    }

    public Comment updateComment(Long id, Comment comment) {
        Comment existing = getCommentById(id);
        existing.setContent(comment.getContent());
        existing.setAuthor(comment.getAuthor());
        existing.setTask(comment.getTask());
        return commentRepository.save(existing);
    }

    public void deleteComment(Long id) {
        commentRepository.deleteById(id);
    }
}
