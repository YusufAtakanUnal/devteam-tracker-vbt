package com.teamtracker.vbt.model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

// Çalışma kaydı: "bir kullanıcı, bir projede, bir gün çalıştı" bilgisi.
// (user, project, date) üçlüsü benzersizdir; aynı gün için tekrar kayıt oluşmaz.
// Faz geçişlerinde otomatik üretilir ve raporlara/takvime kaynak olur.
@Entity
@Getter
@Setter
@AllArgsConstructor
@Table(
        name = "worklog",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "project_id", "date"})
)
public class WorkLog
{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "project_id")
    private Project project;

    private LocalDate date;

    public WorkLog() {

    }
}
