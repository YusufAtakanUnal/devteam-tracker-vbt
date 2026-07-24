package com.teamtracker.vbt.controller;

import com.teamtracker.vbt.dto.request.WorkLogRequest;
import com.teamtracker.vbt.dto.response.WorkLogResponse;
import com.teamtracker.vbt.mapper.WorkLogMapper;
import com.teamtracker.vbt.model.WorkLog;
import com.teamtracker.vbt.service.WorkLogService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Çalışma kaydı (worklog) CRUD uçları. Worklog'lar normalde faz geçişinde otomatik oluşur
// (kullanıcı + proje + gün); bu uçlar elle yönetim/düzeltme içindir. Raporlama için bkz. ReportController.
@RestController
@RequestMapping("/api/worklogs")
public class WorkLogController {

    private final WorkLogService workLogService;
    private final WorkLogMapper workLogMapper;

    public WorkLogController(WorkLogService workLogService, WorkLogMapper workLogMapper) {
        this.workLogService = workLogService;
        this.workLogMapper = workLogMapper;
    }

    @GetMapping
    public List<WorkLogResponse> getAllWorkLogs() {
        return workLogService.getAllWorkLogs().stream()
                .map(workLogMapper::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public WorkLogResponse getWorkLogById(@PathVariable Long id) {
        return workLogMapper.toResponse(workLogService.getWorkLogById(id));
    }

    @PostMapping
    public WorkLogResponse createWorkLog(@Valid @RequestBody WorkLogRequest request) {
        WorkLog workLog = workLogMapper.toEntity(request);
        return workLogMapper.toResponse(workLogService.createWorkLog(workLog));
    }

    @PutMapping("/{id}")
    public WorkLogResponse updateWorkLog(@PathVariable Long id, @Valid @RequestBody WorkLogRequest request) {
        WorkLog workLog = workLogMapper.toEntity(request);
        return workLogMapper.toResponse(workLogService.updateWorkLog(id, workLog));
    }

    @DeleteMapping("/{id}")
    public void deleteWorkLog(@PathVariable Long id) {
        workLogService.deleteWorkLog(id);
    }
}
