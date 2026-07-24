package com.teamtracker.vbt.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;


// Sistem kullanıcısı. Email ile giriş yapar; parola BCrypt ile hash'li saklanır.
// Bir kullanıcının bir rolü, üstlendiği görevleri, üye olduğu projeleri ve çalışma kayıtları vardır.
@Entity
@Table(name = "users")
@Getter
@Setter
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String name;

    @Email
    @Column(unique = true)
    private String email;

    // BCrypt ile hash'lenmis parola (asla duz metin saklanmaz)
    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    private Role role;

    @OneToMany(mappedBy = "assignee")
    private List<Task> tasks;

    @ManyToMany
    @JoinTable(
            name = "user_projects",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "project_id")
    )
    private List<Project> projects;

    @OneToMany(mappedBy = "user")
    private List<WorkLog> workLogs;

    public User() {

    }
}
