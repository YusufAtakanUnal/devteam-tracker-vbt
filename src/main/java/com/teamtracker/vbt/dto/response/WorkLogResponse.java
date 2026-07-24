package com.teamtracker.vbt.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
public class WorkLogResponse {

    private Long id;
    private String userName;
    private String projectName;
    private LocalDate date;
}
