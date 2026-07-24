package com.teamtracker.vbt.repository;

import com.teamtracker.vbt.model.Project;
import com.teamtracker.vbt.model.User;
import com.teamtracker.vbt.model.WorkLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDate;
import java.util.Optional;

public interface WorkLogRepository extends JpaRepository<WorkLog, Long>, JpaSpecificationExecutor<WorkLog> {
    Optional<WorkLog> findByUserAndProjectAndDate(User user, Project project, LocalDate date);
}
