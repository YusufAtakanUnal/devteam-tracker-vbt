package com.teamtracker.vbt.model;

// Görevin faz akışındaki durumu. SIRA ÖNEMLİDİR: "ilerlet" işlemi görevi
// bu enum'daki bir sonraki değere taşır (soldan sağa). Aşamalar üç gruba ayrılır:
//   Analiz (ANALYST) -> Geliştirme (geliştiriciler) -> Test (TESTER).
// PHASE: başlangıç/placeholder durum; ilk ilerletmede ANALYSIS_BACKLOG'a geçer.
public enum TaskStatus {
    PHASE,                  // başlangıç (henüz akışa girmemiş)
    ANALYSIS_BACKLOG,       // analiz sırası bekliyor
    DOC_PREPARATION,        // doküman hazırlama
    DOC_REVISION,           // doküman revizyon
    COMPLETED_ANALYSIS,     // analiz tamamlandı
    DEVELOPMENT_BACKLOG,    // geliştirme sırası bekliyor
    IN_DEVELOPMENT,         // geliştirmede
    DEVELOPMENT_COMPLETED,  // geliştirme tamamlandı
    TEST_BACKLOG,           // test sırası bekliyor
    IN_TEST,                // testte
    TEST_COMPLETED          // test tamamlandı (son aşama)
}
