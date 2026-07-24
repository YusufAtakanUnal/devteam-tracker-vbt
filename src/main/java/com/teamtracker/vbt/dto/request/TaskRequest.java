package com.teamtracker.vbt.dto.request;

import com.teamtracker.vbt.model.Priority;
import com.teamtracker.vbt.model.Section;
import com.teamtracker.vbt.model.TaskType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.Set;

@Getter
@Setter
public class TaskRequest {

    @NotBlank
    @Size(min = 1, max = 255)
    private String title;

    private String description;

    // Opsiyonel; bos gelirse TASK varsayilir. BUG secilirse hata kaydi olur.
    private TaskType type;

    @NotNull
    private Section section;

    private Priority priority;
    private LocalDate startDate;
    private LocalDate endDate;

    @NotNull
    private LocalDate dueDate;

    // Iliskiler nesne olarak degil, id olarak gelir
    private Long assigneeId;
    private Long projectId;
    private Set<Long> tagIds;
}
