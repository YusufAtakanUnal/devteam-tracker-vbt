package com.teamtracker.vbt.dto.response;

import com.teamtracker.vbt.model.AttachmentKind;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class AttachmentResponse {
    private Long id;
    private String originalName;
    private String contentType;
    private long sizeBytes;
    private AttachmentKind kind;
    private boolean image;        // arayuzde onizleme yapmak icin kolaylik
    private String aiSummary;     // "Ekran goruntusu / gorsel dosya" gibi
    private String downloadUrl;   // /api/attachments/{id}/download
    private Long commentId;
    private String uploadedByName;
    private LocalDateTime createdAt;
}
