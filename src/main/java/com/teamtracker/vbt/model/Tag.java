package com.teamtracker.vbt.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

// Etiket. Görevlere many-to-many bağlanır (task_tags). Adı benzersizdir.
@Entity
@Getter
@Setter
@AllArgsConstructor
@Table(name = "tag")
public class Tag
{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(unique = true)
    private String name;

    @ManyToMany(mappedBy = "tags")
    private Set<Task> tasks;


    public Tag() {

    }
}
