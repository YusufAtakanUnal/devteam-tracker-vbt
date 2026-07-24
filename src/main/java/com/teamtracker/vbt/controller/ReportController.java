package com.teamtracker.vbt.controller;

import com.teamtracker.vbt.dto.response.ActivityLogResponse;
import com.teamtracker.vbt.dto.response.WorkLogResponse;
import com.teamtracker.vbt.mapper.WorkLogMapper;
import com.teamtracker.vbt.model.ActivityLog;
import com.teamtracker.vbt.model.Role;
import com.teamtracker.vbt.model.User;
import com.teamtracker.vbt.security.AppUserDetails;
import com.teamtracker.vbt.service.ActivityLogService;
import com.teamtracker.vbt.service.WorkLogService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

// Raporlama uçları: proje olay günlüğü (timeline), görev geçmişi, kullanıcı bazlı takvim
// ("x. günde ne yaptım") ve çok kriterli çalışma kaydı raporu.
// Kapsam: PM tüm kullanıcıları görebilir; diğer roller yalnızca kendi verilerini görür.
@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final WorkLogService workLogService;
    private final WorkLogMapper workLogMapper;
    private final ActivityLogService activityLogService;

    public ReportController(WorkLogService workLogService, WorkLogMapper workLogMapper,
                            ActivityLogService activityLogService) {
        this.workLogService = workLogService;
        this.workLogMapper = workLogMapper;
        this.activityLogService = activityLogService;
    }

    // Proje bazli olay gunlugu: "x projesinde sirasiyla neler olmus" (en yeni ustte)
    @GetMapping("/activity")
    public List<ActivityLogResponse> projectActivity(@RequestParam Long projectId) {
        return activityLogService.byProject(projectId).stream().map(this::toActivity).toList();
    }

    // Tek bir gorevin olay gecmisi (zaman sirasina gore)
    @GetMapping("/activity/task/{taskId}")
    public List<ActivityLogResponse> taskActivity(@PathVariable Long taskId) {
        return activityLogService.byTask(taskId).stream().map(this::toActivity).toList();
    }

    private ActivityLogResponse toActivity(ActivityLog a) {
        return ActivityLogResponse.builder()
                .id(a.getId())
                .type(a.getType())
                .message(a.getMessage())
                .taskId(a.getTask() != null ? a.getTask().getId() : null)
                .taskTitle(a.getTask() != null ? a.getTask().getTitle() : null)
                .projectName(a.getProject() != null ? a.getProject().getName() : null)
                .actorName(a.getActor() != null ? a.getActor().getName() : null)
                .createdAt(a.getCreatedAt())
                .build();
    }

    // Cok kriterli calisma raporu
    // Ornek: GET /api/reports/worklogs?projectId=1&role=BACKEND_DEVELOPER&startDate=2026-07-01&endDate=2026-07-31
    // Kapsam: PM tum kullanicilari gorebilir; diger roller yalnizca kendi kayitlarini goruntuler.
    @GetMapping("/worklogs")
    public List<WorkLogResponse> worklogReport(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @AuthenticationPrincipal AppUserDetails currentUser) {
        Long effectiveUserId = scopeUserId(userId, currentUser);
        return workLogService.report(effectiveUserId, projectId, role, startDate, endDate)
                .stream()
                .map(workLogMapper::toResponse)
                .toList();
    }

    // Takvim: "x. gunde ne yaptim". Bir kullanicinin tarih araligindaki tum olaylari.
    // Kapsam: PM istedigi userId'yi verebilir; diger roller yalnizca kendi gunlerini gorur.
    @GetMapping("/calendar")
    public List<ActivityLogResponse> calendar(
            @RequestParam(required = false) Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @AuthenticationPrincipal AppUserDetails currentUser) {
        Long effectiveUserId = scopeUserId(userId, currentUser);
        // scopeUserId PM + userId=null durumunda null doner; takvim tek kisilik oldugundan
        // bu durumda giris yapan PM'in kendi gunlerini gosteririz.
        if (effectiveUserId == null) {
            effectiveUserId = currentUser.getUser().getId();
        }
        return activityLogService.byActorBetween(effectiveUserId, startDate, endDate)
                .stream().map(this::toActivity).toList();
    }

    // PM ise istenen userId'ye izin ver (null = tumu); degilse her zaman kendi id'sine sabitle.
    private Long scopeUserId(Long requestedUserId, AppUserDetails currentUser) {
        User me = currentUser.getUser();
        if (me.getRole() == Role.PROJECT_MANAGER) {
            return requestedUserId;
        }
        return me.getId();
    }
}
