package com.teamtracker.vbt.service;

import com.teamtracker.vbt.exception.NotFoundException;
import com.teamtracker.vbt.model.Role;
import com.teamtracker.vbt.model.WorkLog;
import com.teamtracker.vbt.repository.WorkLogRepository;
import com.teamtracker.vbt.specification.WorkLogSpecification;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

// Çalışma kaydı iş kuralları: CRUD ve çok kriterli raporlama (kullanıcı + proje + rol + tarih),
// kriterler WorkLogSpecification ile dinamik olarak birleştirilir.
@Service
public class WorkLogService {

    private final WorkLogRepository workLogRepository;

    public WorkLogService(WorkLogRepository workLogRepository) {
        this.workLogRepository = workLogRepository;
    }

    public List<WorkLog> getAllWorkLogs() {
        return workLogRepository.findAll();
    }

    public WorkLog getWorkLogById(Long id) {
        return workLogRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("WorkLog not found: " + id));
    }

    public WorkLog createWorkLog(WorkLog workLog) {
        return workLogRepository.save(workLog);
    }

    public WorkLog updateWorkLog(Long id, WorkLog workLog) {
        WorkLog existing = getWorkLogById(id);
        existing.setUser(workLog.getUser());
        existing.setProject(workLog.getProject());
        existing.setDate(workLog.getDate());
        return workLogRepository.save(existing);
    }

    public void deleteWorkLog(Long id) {
        workLogRepository.deleteById(id);
    }

    // Raporlama: kullanici + proje + rol + tarih araligi kriterleri tek sorguda birlesir
    public List<WorkLog> report(Long userId, Long projectId, Role role,
                                LocalDate startDate, LocalDate endDate) {
        Specification<WorkLog> spec = Specification
                .where(WorkLogSpecification.hasUser(userId))
                .and(WorkLogSpecification.hasProject(projectId))
                .and(WorkLogSpecification.hasRole(role))
                .and(WorkLogSpecification.betweenDates(startDate, endDate));
        return workLogRepository.findAll(spec);
    }
}
