package com.teamtracker.vbt.repository;

import com.teamtracker.vbt.model.Attachment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AttachmentRepository extends JpaRepository<Attachment, Long> {
    List<Attachment> findByTaskIdOrderByCreatedAtAsc(Long taskId);
}
