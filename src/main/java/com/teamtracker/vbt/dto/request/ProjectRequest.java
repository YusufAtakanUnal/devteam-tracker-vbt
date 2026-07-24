package com.teamtracker.vbt.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class ProjectRequest {

    @NotBlank
    private String name;

    private String description;
    private LocalDate startDate;
}
