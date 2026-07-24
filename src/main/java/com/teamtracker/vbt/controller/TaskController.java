package com.teamtracker.vbt.controller;

import com.teamtracker.vbt.dto.request.AdvanceRequest;
import com.teamtracker.vbt.dto.request.TaskRequest;
import com.teamtracker.vbt.dto.response.TaskResponse;
import com.teamtracker.vbt.mapper.TaskMapper;
import com.teamtracker.vbt.model.Priority;
import com.teamtracker.vbt.model.Section;
import com.teamtracker.vbt.model.Task;
import com.teamtracker.vbt.model.TaskStatus;
import com.teamtracker.vbt.model.TaskType;
import com.teamtracker.vbt.security.AppUserDetails;
import com.teamtracker.vbt.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/tasks")
@Tag(name = "Task", description = "Gorev islemleri (CRUD, faz gecisi, filtreleme)")
public class TaskController {

    private final TaskService taskService;
    private final TaskMapper taskMapper;

    public TaskController(TaskService taskService, TaskMapper taskMapper) {
        this.taskService = taskService;
        this.taskMapper = taskMapper;
    }

    // Sayfalama + dinamik filtreleme
    // Ornek: GET /api/tasks?page=0&size=10&sort=dueDate,asc&section=BACKEND&status=IN_DEVELOPMENT
    @Operation(summary = "Gorevleri listele",
            description = "Sayfalama ve dinamik filtreleme ile gorevleri doner")
    @ApiResponse(responseCode = "200", description = "Basarili")
    @GetMapping
    public Page<TaskResponse> getAllTasks(
            @RequestParam(required = false) TaskType type,
            @RequestParam(required = false) Section section,
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) Priority priority,
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) Long assigneeId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            Pageable pageable) {
        // Gorev panosu ortak calisma alanidir: herkes tum akisi (tum asamalari) gorur;
        // boylece gorev bir sonraki role devredilince panodan kaybolmaz.
        // assigneeId verilirse istege bagli olarak kullaniciya gore filtrelenir.
        return taskService.search(type, section, status, priority, tag, assigneeId, startDate, endDate, pageable)
                .map(taskMapper::toResponse);
    }

    @Operation(summary = "Gorev getir", description = "ID ile tek gorev doner")
    @ApiResponse(responseCode = "200", description = "Basarili")
    @ApiResponse(responseCode = "404", description = "Gorev bulunamadi")
    @GetMapping("/{id}")
    public TaskResponse getTaskById(@PathVariable Long id) {
        return taskMapper.toResponse(taskService.getTaskById(id));
    }

    @Operation(summary = "Gorev olustur",
            description = "Yalnizca ANALYST rolu olusturabilir. Islemi yapan, giris yapan kullanicidir.")
    @ApiResponse(responseCode = "200", description = "Olusturuldu")
    @ApiResponse(responseCode = "400", description = "Dogrulama hatasi veya yetki yok")
    @PostMapping
    public TaskResponse createTask(@Valid @RequestBody TaskRequest request,
                                   @AuthenticationPrincipal AppUserDetails currentUser) {
        Task task = taskMapper.toEntity(request);
        // Actor artik elle gecilmez; giris yapan kullanicidan gelir
        return taskMapper.toResponse(taskService.createTask(task, currentUser.getUser().getId()));
    }

    @Operation(summary = "Faz gecisi",
            description = "Gorevi bir sonraki asamaya alir. assigneeId verilirse gorev o kisiye atanir "
                    + "(rolu asamaya uygun olmali); verilmezse asamaya gore otomatik atanir. "
                    + "note verilirse devir notu olarak yorum eklenir (yazar: giris yapan kullanici).")
    @PostMapping("/{id}/advance")
    public TaskResponse advanceTask(@PathVariable Long id,
                                    @RequestBody(required = false) AdvanceRequest body,
                                    @AuthenticationPrincipal AppUserDetails currentUser) {
        Long assigneeId = body != null ? body.getAssigneeId() : null;
        String note = body != null ? body.getNote() : null;
        return taskMapper.toResponse(
                taskService.advanceTask(id, assigneeId, note, currentUser.getUser()));
    }

    @PutMapping("/{id}")
    public TaskResponse updateTask(@PathVariable Long id, @Valid @RequestBody TaskRequest request) {
        Task task = taskMapper.toEntity(request);
        return taskMapper.toResponse(taskService.updateTask(id, task));
    }

    // Gorev silmeyi yalnizca ANALYST yapabilir
    @PreAuthorize("hasRole('ANALYST')")
    @DeleteMapping("/{id}")
    public void deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
    }
}
