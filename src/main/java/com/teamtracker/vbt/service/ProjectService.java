package com.teamtracker.vbt.service;

import com.teamtracker.vbt.exception.BadRequestException;
import com.teamtracker.vbt.exception.NotFoundException;
import com.teamtracker.vbt.model.Project;
import com.teamtracker.vbt.model.Role;
import com.teamtracker.vbt.model.User;
import com.teamtracker.vbt.repository.ProjectRepository;
import com.teamtracker.vbt.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

// Proje iş kuralları: CRUD ve projeye kişi ekleme. Üyelik ilişkisinin sahibi User tarafı
// (user_projects) olduğu için üye eklerken User üzerinden kaydedilir.
@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public ProjectService(ProjectRepository projectRepository, UserRepository userRepository) {
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
    }

    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }

    public Project getProjectById(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Project not found: " + id));
    }

    public Project createProject(Project project) {
        return projectRepository.save(project);
    }

    public Project updateProject(Long id, Project project) {
        Project existing = getProjectById(id);
        existing.setName(project.getName());
        existing.setDescription(project.getDescription());
        existing.setStartDate(project.getStartDate());
        return projectRepository.save(existing);
    }

    public void deleteProject(Long id) {
        projectRepository.deleteById(id);
    }

    // KURAL 4: Projeye kisi eklemeyi yalnizca PROJECT_MANAGER yapabilir
    public Project addMember(Long projectId, Long userId, Long actorId) {
        User actor = userRepository.findById(actorId)
                .orElseThrow(() -> new NotFoundException("Actor user not found: " + actorId));
        if (actor.getRole() != Role.PROJECT_MANAGER) {
            throw new BadRequestException("Projeye kisi eklemeyi yalnizca PROJECT_MANAGER yapabilir");
        }

        Project project = getProjectById(projectId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found: " + userId));

        // Iliskinin sahibi User.projects tarafi (user_projects ara tablosu).
        // Bu yuzden birlestirmeyi User uzerinden yapip User'i kaydediyoruz.
        if (user.getProjects() == null) {
            user.setProjects(new ArrayList<>());
        }
        if (!user.getProjects().contains(project)) {
            user.getProjects().add(project);
            userRepository.save(user);
        }
        return getProjectById(projectId);
    }
}
