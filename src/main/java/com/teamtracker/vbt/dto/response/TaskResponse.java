package com.teamtracker.vbt.dto.response;

import com.teamtracker.vbt.model.Priority;
import com.teamtracker.vbt.model.Section;
import com.teamtracker.vbt.model.TaskStatus;
import com.teamtracker.vbt.model.TaskType;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class TaskResponse {

    private Long id;
    private String title;
    private TaskType type;
    private TaskStatus status;
    private Section section;
    private Priority priority;

    // Iliskiler duzlestirilmis: nesne yerine sadece ihtiyac duyulan alan
    private Long assigneeId;
    private String assigneeName;
    private String projectName;
    private List<String> tagNames;
    private int commentCount;
}
