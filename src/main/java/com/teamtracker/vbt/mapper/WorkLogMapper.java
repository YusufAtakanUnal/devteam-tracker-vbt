package com.teamtracker.vbt.mapper;

import com.teamtracker.vbt.dto.request.WorkLogRequest;
import com.teamtracker.vbt.dto.response.WorkLogResponse;
import com.teamtracker.vbt.exception.NotFoundException;
import com.teamtracker.vbt.model.WorkLog;
import com.teamtracker.vbt.repository.ProjectRepository;
import com.teamtracker.vbt.repository.UserRepository;
import org.springframework.stereotype.Component;

// WorkLogRequest <-> WorkLog <-> WorkLogResponse dönüşümleri.
// Response'ta kullanıcı ve proje adları düzleştirilerek verilir.
@Component
public class WorkLogMapper {

    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;

    public WorkLogMapper(UserRepository userRepository, ProjectRepository projectRepository) {
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
    }

    public WorkLog toEntity(WorkLogRequest req) {
        WorkLog workLog = new WorkLog();
        workLog.setDate(req.getDate());

        if (req.getUserId() != null) {
            workLog.setUser(userRepository.findById(req.getUserId())
                    .orElseThrow(() -> new NotFoundException("User not found: " + req.getUserId())));
        }
        if (req.getProjectId() != null) {
            workLog.setProject(projectRepository.findById(req.getProjectId())
                    .orElseThrow(() -> new NotFoundException("Project not found: " + req.getProjectId())));
        }
        return workLog;
    }

    public WorkLogResponse toResponse(WorkLog workLog) {
        return WorkLogResponse.builder()
                .id(workLog.getId())
                .userName(workLog.getUser() != null ? workLog.getUser().getName() : null)
                .projectName(workLog.getProject() != null ? workLog.getProject().getName() : null)
                .date(workLog.getDate())
                .build();
    }
}
