package com.teamtracker.vbt.repository;

import com.teamtracker.vbt.model.ActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {

    // Bir projenin olaylari, en yeni ustte
    List<ActivityLog> findByProjectIdOrderByCreatedAtDesc(Long projectId);

    // Bir gorevin olaylari, zaman sirasina gore
    List<ActivityLog> findByTaskIdOrderByCreatedAtAsc(Long taskId);

    // Takvim: bir kullanicinin belirli tarih araligindaki olaylari ("o gun ne yaptim")
    List<ActivityLog> findByActorIdAndCreatedAtBetweenOrderByCreatedAtAsc(
            Long actorId, LocalDateTime start, LocalDateTime end);

    // Gorev silinirken o goreve ait olay kayitlarini temizlemek icin
    void deleteByTaskId(Long taskId);
}
