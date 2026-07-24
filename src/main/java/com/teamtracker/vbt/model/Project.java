package com.teamtracker.vbt.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;


// Proje. Üyeleri (many-to-many: user_projects) ve görevleri vardır.
// Projeye kişi ekleme/oluşturma/silme yalnızca PROJECT_MANAGER tarafından yapılır.
@Entity
@Getter
@Setter
@AllArgsConstructor
@Table(name = "projects")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String name;
    private String description;

    private LocalDate startDate;
    private LocalDate endDate;

    @ManyToMany(mappedBy = "projects")
    private List<User> members;

    @OneToMany(mappedBy = "project")
    private List<Task> tasks;

    public Project() {

    }
}
