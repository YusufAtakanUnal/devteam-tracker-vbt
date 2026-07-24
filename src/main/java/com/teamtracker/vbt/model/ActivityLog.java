package com.teamtracker.vbt.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

// Proje bazlı olay kaydı. "x projesinde sırasıyla neler olmuş" raporunu besler.
@Entity
@Getter
@Setter
@AllArgsConstructor
@Table(name = "activity_log")
public class ActivityLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id")
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_id")
    private Task task;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_id")
    private User actor;

    @Enumerated(EnumType.STRING)
    private ActivityType type;

    // Insan tarafindan okunabilir aciklama (ornek: "Gorev IN_TEST fazina gecti")
    @Column(length = 500)
    private String message;

    private LocalDateTime createdAt;

    public ActivityLog() {
    }
}
