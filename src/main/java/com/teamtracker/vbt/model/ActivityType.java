package com.teamtracker.vbt.model;

// Proje raporunda görünen olay türleri (zaman sırasına göre listelenir).
public enum ActivityType {
    TASK_CREATED,      // görev/bug oluşturuldu
    TASK_ADVANCED,     // görev bir sonraki faza geçti
    TASK_ASSIGNED,     // görev bir kullanıcıya atandı
    COMMENT_ADDED,     // yorum/devir notu eklendi
    ATTACHMENT_ADDED   // dosya (ss/görsel) eklendi
}
