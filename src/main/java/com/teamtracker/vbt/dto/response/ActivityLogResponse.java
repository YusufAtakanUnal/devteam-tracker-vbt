package com.teamtracker.vbt.dto.response;

import com.teamtracker.vbt.model.ActivityType;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class ActivityLogResponse {
    private Long id;
    private ActivityType type;
    private String message;
    private Long taskId;
    private String taskTitle;
    private String projectName;
    private String actorName;
    private LocalDateTime createdAt;
}
