package com.teamtracker.vbt.dto.request;

import lombok.Getter;
import lombok.Setter;

// Faz gecisi (ilerlet) istegi. Ikisi de opsiyonel:
// - assigneeId: yeni asamada gorevin atanacagi kisi (rolu asamaya uygun olmali)
// - note: devir notu; bu asamada ne yapildi / sıradakine ne lazim. Yorum olarak kaydedilir.
@Getter
@Setter
public class AdvanceRequest {
    private Long assigneeId;
    private String note;
}
