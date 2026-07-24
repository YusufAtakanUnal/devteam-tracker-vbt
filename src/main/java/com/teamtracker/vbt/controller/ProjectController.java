package com.teamtracker.vbt.controller;

import com.teamtracker.vbt.dto.request.ProjectRequest;
import com.teamtracker.vbt.dto.response.ProjectResponse;
import com.teamtracker.vbt.mapper.ProjectMapper;
import com.teamtracker.vbt.model.Project;
import com.teamtracker.vbt.security.AppUserDetails;
import com.teamtracker.vbt.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Proje uçları. Okuma herkese açık; oluşturma/güncelleme/silme ve projeye kişi ekleme
// yalnızca PROJECT_MANAGER'a aittir (@PreAuthorize).
@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;
    private final ProjectMapper projectMapper;

    public ProjectController(ProjectService projectService, ProjectMapper projectMapper) {
        this.projectService = projectService;
        this.projectMapper = projectMapper;
    }

    @GetMapping
    public List<ProjectResponse> getAllProjects() {
        return projectService.getAllProjects().stream()
                .map(projectMapper::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public ProjectResponse getProjectById(@PathVariable Long id) {
        return projectMapper.toResponse(projectService.getProjectById(id));
    }

    @PreAuthorize("hasRole('PROJECT_MANAGER')")
    @PostMapping
    public ProjectResponse createProject(@Valid @RequestBody ProjectRequest request) {
        Project project = projectMapper.toEntity(request);
        return projectMapper.toResponse(projectService.createProject(project));
    }

    @PreAuthorize("hasRole('PROJECT_MANAGER')")
    @PutMapping("/{id}")
    public ProjectResponse updateProject(@PathVariable Long id, @Valid @RequestBody ProjectRequest request) {
        Project project = projectMapper.toEntity(request);
        return projectMapper.toResponse(projectService.updateProject(id, project));
    }

    // Projeye kisi ekleme (yalnizca PROJECT_MANAGER). Islemi yapan giris yapan kullanicidir.
    @PreAuthorize("hasRole('PROJECT_MANAGER')")
    @PostMapping("/{id}/members")
    public ProjectResponse addMember(@PathVariable Long id,
                                     @RequestParam Long userId,
                                     @AuthenticationPrincipal AppUserDetails currentUser) {
        return projectMapper.toResponse(
                projectService.addMember(id, userId, currentUser.getUser().getId()));
    }

    @PreAuthorize("hasRole('PROJECT_MANAGER')")
    @DeleteMapping("/{id}")
    public void deleteProject(@PathVariable Long id) {
        projectService.deleteProject(id);
    }
}
