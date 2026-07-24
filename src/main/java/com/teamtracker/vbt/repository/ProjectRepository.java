package com.teamtracker.vbt.repository;

import com.teamtracker.vbt.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, Long>
{

}
