package com.teamtracker.vbt.model;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Entity
@AllArgsConstructor
@Getter
@Setter
@Table(name = "tasks")
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(min = 1, max = 255)
    private String title;
    private String description;

    // Gorev turu: TASK (varsayilan) veya BUG.
    // NOT: DB'de nullable birakildi; boylece mevcut (dolu) tasks tablosuna
    // ddl-auto=update ile kolon eklenirken "contains null values" hatasi olusmaz.
    // Yeni kayitlarda deger her zaman set edilir (alan varsayilani + mapper TASK'a ceker).
    @Enumerated(EnumType.STRING)
    private TaskType type = TaskType.TASK;

    @Enumerated(EnumType.STRING)
    private Section section;
    @Enumerated(EnumType.STRING)
    private TaskStatus status;
    @Enumerated(EnumType.STRING)
    private Priority priority;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate dueDate;

    @ManyToOne
    @JoinColumn(name = "assignee_id")
    private User assignee;

    @ManyToOne
    @JoinColumn(name = "project_id")
    private Project project;

    @OneToMany(mappedBy = "task",
    cascade = CascadeType.ALL,
    orphanRemoval = true)
    private List<Comment> comments;

    @ManyToMany
    @JoinTable(
            name = "task_tags",
            joinColumns = @JoinColumn(name = "task_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private Set<Tag> tags;

    public Task() {

    }

}
