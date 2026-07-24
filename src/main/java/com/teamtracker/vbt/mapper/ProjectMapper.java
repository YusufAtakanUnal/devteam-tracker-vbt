package com.teamtracker.vbt.mapper;

import com.teamtracker.vbt.dto.request.ProjectRequest;
import com.teamtracker.vbt.dto.response.ProjectResponse;
import com.teamtracker.vbt.model.Project;
import org.springframework.stereotype.Component;

// ProjectRequest <-> Project <-> ProjectResponse dönüşümleri.
// Response'ta üye ve görev sayıları (memberCount/taskCount) düzleştirilerek verilir.
@Component
public class ProjectMapper {

    public Project toEntity(ProjectRequest req) {
        Project project = new Project();
        project.setName(req.getName());
        project.setDescription(req.getDescription());
        project.setStartDate(req.getStartDate());
        return project;
    }

    public ProjectResponse toResponse(Project project) {
        return ProjectResponse.builder()
                .id(project.getId())
                .name(project.getName())
                .description(project.getDescription())
                .startDate(project.getStartDate())
                .memberCount(project.getMembers() == null ? 0 : project.getMembers().size())
                .taskCount(project.getTasks() == null ? 0 : project.getTasks().size())
                .build();
    }
}
