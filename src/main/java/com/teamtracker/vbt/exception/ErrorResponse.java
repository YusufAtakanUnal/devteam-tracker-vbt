package com.teamtracker.vbt.exception;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Map;

@Getter
@Builder
public class ErrorResponse {
    private int status;
    private String error;
    private String message;
    private LocalDateTime timestamp;
    // Dogrulama hatalarinda alan bazli mesajlar (opsiyonel)
    private Map<String, String> fieldErrors;
}
