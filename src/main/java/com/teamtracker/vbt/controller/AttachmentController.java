package com.teamtracker.vbt.controller;

import com.teamtracker.vbt.dto.response.AttachmentResponse;
import com.teamtracker.vbt.model.ActivityType;
import com.teamtracker.vbt.model.Attachment;
import com.teamtracker.vbt.model.AttachmentKind;
import com.teamtracker.vbt.security.AppUserDetails;
import com.teamtracker.vbt.service.ActivityLogService;
import com.teamtracker.vbt.service.AttachmentService;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;

// Dosya ekleme uçları: bir göreve (isteğe bağlı bir yoruma) dosya yükleme, listeleme ve indirme.
// Yüklemede MIME türüne göre görsel/ekran görüntüsü otomatik algılanır (bkz. AttachmentService).
// Görseller tarayıcıda inline gösterilebilsin diye indirme ucu Content-Disposition ayarlar.
@RestController
@RequestMapping("/api")
public class AttachmentController {

    private final AttachmentService attachmentService;
    private final ActivityLogService activityLogService;

    public AttachmentController(AttachmentService attachmentService,
                                ActivityLogService activityLogService) {
        this.attachmentService = attachmentService;
        this.activityLogService = activityLogService;
    }

    // Bir goreve dosya yukle. commentId verilirse ilgili yoruma baglanir.
    // multipart/form-data: file (zorunlu), commentId (opsiyonel)
    @PostMapping(value = "/tasks/{taskId}/attachments", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public AttachmentResponse upload(@PathVariable Long taskId,
                                     @RequestParam("file") MultipartFile file,
                                     @RequestParam(value = "commentId", required = false) Long commentId,
                                     @AuthenticationPrincipal AppUserDetails currentUser) {
        Attachment saved = attachmentService.store(taskId, commentId, file, currentUser.getUser());
        String what = saved.getKind() == AttachmentKind.IMAGE ? "Gorsel/ekran goruntusu" : "Dosya";
        activityLogService.record(saved.getTask(), currentUser.getUser(),
                ActivityType.ATTACHMENT_ADDED, what + " eklendi: " + saved.getOriginalName());
        return toResponse(saved);
    }

    // Bir gorevin tum eklerini listele
    @GetMapping("/tasks/{taskId}/attachments")
    public List<AttachmentResponse> listByTask(@PathVariable Long taskId) {
        return attachmentService.listByTask(taskId).stream().map(this::toResponse).toList();
    }

    // Dosyayi indir/goruntule (arayuz auth'lu fetch ile blob olarak alir)
    @GetMapping("/attachments/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable Long id) {
        Attachment att = attachmentService.get(id);
        Resource resource = new FileSystemResource(attachmentService.resolve(att));
        MediaType mediaType = att.getContentType() != null
                ? MediaType.parseMediaType(att.getContentType())
                : MediaType.APPLICATION_OCTET_STREAM;
        // Gorseller tarayicida inline goruntulenir; digerleri indirilir
        ContentDisposition disposition = ContentDisposition
                .builder(att.getKind() == AttachmentKind.IMAGE ? "inline" : "attachment")
                .filename(att.getOriginalName(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(resource);
    }

    private AttachmentResponse toResponse(Attachment att) {
        return AttachmentResponse.builder()
                .id(att.getId())
                .originalName(att.getOriginalName())
                .contentType(att.getContentType())
                .sizeBytes(att.getSizeBytes())
                .kind(att.getKind())
                .image(att.getKind() == AttachmentKind.IMAGE)
                .aiSummary(att.getAiSummary())
                .downloadUrl("/api/attachments/" + att.getId() + "/download")
                .commentId(att.getComment() != null ? att.getComment().getId() : null)
                .uploadedByName(att.getUploadedBy() != null ? att.getUploadedBy().getName() : null)
                .createdAt(att.getCreatedAt())
                .build();
    }
}
