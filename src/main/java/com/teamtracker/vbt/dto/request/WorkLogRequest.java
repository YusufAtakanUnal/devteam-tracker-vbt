package com.teamtracker.vbt.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class WorkLogRequest {

    @NotNull
    private Long userId;

    @NotNull
    private Long projectId;

    @NotNull
    private LocalDate date;
}
