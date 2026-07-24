package com.teamtracker.vbt.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

// Bir göreve (ve isteğe bağlı bir yoruma) eklenen dosya.
// Dosya içeriği diskte tutulur; burada yalnızca metadata saklanır.
@Entity
@Getter
@Setter
@AllArgsConstructor
@Table(name = "attachment")
public class Attachment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Kullanicinin gordugu orijinal dosya adi
    private String originalName;

    // Diskte saklanan benzersiz ad (UUID)
    private String storedName;

    private String contentType;
    private long sizeBytes;

    // MIME'a gore otomatik: IMAGE ise arayuzde onizleme/"ekran goruntusu" olarak gosterilir
    @Enumerated(EnumType.STRING)
    private AttachmentKind kind;

    // Basit "dosya anlama": tur tespitine gore uretilen kisa aciklama
    private String aiSummary;

    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_id")
    private Task task;

    // Yorum uzerinden yuklendiyse ilgili yorum; dogrudan goreve eklendiyse null
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "comment_id")
    private Comment comment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uploaded_by")
    private User uploadedBy;

    public Attachment() {
    }
}
