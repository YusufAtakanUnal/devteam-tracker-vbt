package com.teamtracker.vbt.service;

import com.teamtracker.vbt.exception.BadRequestException;
import com.teamtracker.vbt.exception.NotFoundException;
import com.teamtracker.vbt.model.Attachment;
import com.teamtracker.vbt.model.AttachmentKind;
import com.teamtracker.vbt.model.Comment;
import com.teamtracker.vbt.model.Task;
import com.teamtracker.vbt.model.User;
import com.teamtracker.vbt.repository.AttachmentRepository;
import com.teamtracker.vbt.repository.CommentRepository;
import com.teamtracker.vbt.repository.TaskRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class AttachmentService {

    private final AttachmentRepository attachmentRepository;
    private final TaskRepository taskRepository;
    private final CommentRepository commentRepository;

    // Dosyalarin yazilacagi disk klasoru (varsayilan: proje kokunde ./uploads)
    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    private Path root;

    public AttachmentService(AttachmentRepository attachmentRepository,
                             TaskRepository taskRepository,
                             CommentRepository commentRepository) {
        this.attachmentRepository = attachmentRepository;
        this.taskRepository = taskRepository;
        this.commentRepository = commentRepository;
    }

    @PostConstruct
    void init() {
        try {
            root = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(root);
        } catch (IOException e) {
            throw new IllegalStateException("Yukleme klasoru olusturulamadi: " + uploadDir, e);
        }
    }

    // Bir goreve (istege bagli bir yoruma) dosya ekler. Icerigi diske yazar, metadata'yi kaydeder.
    public Attachment store(Long taskId, Long commentId, MultipartFile file, User uploader) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Bos dosya yuklenemez");
        }
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new NotFoundException("Task not found: " + taskId));

        Comment comment = null;
        if (commentId != null) {
            comment = commentRepository.findById(commentId)
                    .orElseThrow(() -> new NotFoundException("Comment not found: " + commentId));
        }

        String original = file.getOriginalFilename() == null ? "dosya" : file.getOriginalFilename();
        String ext = "";
        int dot = original.lastIndexOf('.');
        if (dot >= 0) {
            ext = original.substring(dot);
        }
        String stored = UUID.randomUUID() + ext;

        try (InputStream in = file.getInputStream()) {
            Path target = root.resolve(stored).normalize();
            // Guvenlik: hedef kok klasorun disina cikmamali
            if (!target.startsWith(root)) {
                throw new BadRequestException("Gecersiz dosya adi");
            }
            Files.copy(in, target);
        } catch (IOException e) {
            throw new IllegalStateException("Dosya kaydedilemedi", e);
        }

        String contentType = file.getContentType();
        AttachmentKind kind = detectKind(contentType);

        Attachment att = new Attachment();
        att.setOriginalName(original);
        att.setStoredName(stored);
        att.setContentType(contentType);
        att.setSizeBytes(file.getSize());
        att.setKind(kind);
        att.setAiSummary(summarize(kind, contentType));
        att.setCreatedAt(LocalDateTime.now());
        att.setTask(task);
        att.setComment(comment);
        att.setUploadedBy(uploader);
        return attachmentRepository.save(att);
    }

    public List<Attachment> listByTask(Long taskId) {
        return attachmentRepository.findByTaskIdOrderByCreatedAtAsc(taskId);
    }

    // Bir gorevin tum eklerini (disk dosyalari + DB kayitlari) siler.
    public void deleteByTask(Long taskId) {
        List<Attachment> atts = attachmentRepository.findByTaskIdOrderByCreatedAtAsc(taskId);
        for (Attachment a : atts) {
            try {
                Files.deleteIfExists(resolve(a));
            } catch (IOException ignored) {
                // Disk dosyasi silinemese de DB kaydini temizlemeye devam et
            }
        }
        attachmentRepository.deleteAll(atts);
    }

    public Attachment get(Long id) {
        return attachmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Attachment not found: " + id));
    }

    // Diskteki dosyanin okunabilir yolu
    public Path resolve(Attachment att) {
        return root.resolve(att.getStoredName()).normalize();
    }

    public boolean isImage(Attachment att) {
        return att.getKind() == AttachmentKind.IMAGE;
    }

    // --- Basit "dosya anlama": MIME turune gore siniflandirma ---

    private AttachmentKind detectKind(String contentType) {
        if (contentType == null) {
            return AttachmentKind.OTHER;
        }
        String ct = contentType.toLowerCase();
        if (ct.startsWith("image/")) {
            return AttachmentKind.IMAGE;
        }
        if (ct.equals("application/pdf")
                || ct.startsWith("text/")
                || ct.contains("word")
                || ct.contains("excel")
                || ct.contains("spreadsheet")
                || ct.contains("presentation")
                || ct.contains("officedocument")) {
            return AttachmentKind.DOCUMENT;
        }
        return AttachmentKind.OTHER;
    }

    private String summarize(AttachmentKind kind, String contentType) {
        String ct = contentType == null ? "bilinmiyor" : contentType;
        return switch (kind) {
            // Kullanicinin istegi: resim atilinca "ekran goruntusu / gorsel" oldugu anlasilir
            case IMAGE -> "Gorsel dosya algilandi; ekran goruntusu olarak degerlendirildi (" + ct + ").";
            case DOCUMENT -> "Belge dosyasi algilandi (" + ct + ").";
            case OTHER -> "Dosya eklendi (" + ct + ").";
        };
    }
}
