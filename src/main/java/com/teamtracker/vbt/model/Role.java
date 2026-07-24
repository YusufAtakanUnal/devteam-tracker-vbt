package com.teamtracker.vbt.model;

// Sistemdeki kullanıcı rolleri. Rol; hem yetkilendirmeyi (kim ne yapabilir)
// hem de görev faz akışında kimin hangi aşamayı üstleneceğini belirler.
// Spring Security'de "ROLE_<AD>" yetkisine çevrilir (bkz. AppUserDetails).
public enum Role
{
    ANALYST,             // Görev/bug oluşturur-siler; analiz aşamalarını yürütür
    BACKEND_DEVELOPER,   // Geliştirme aşamalarını üstlenebilir
    FRONTEND_DEVELOPER,  // Geliştirme aşamalarını üstlenebilir
    DEVOPS_DEVELOPER,    // Geliştirme aşamalarını üstlenebilir
    DATA_DEVELOPER,      // Geliştirme aşamalarını üstlenebilir
    TESTER,              // Test aşamalarını üstlenir
    PROJECT_MANAGER,     // Kullanıcı/proje yönetimi; tüm raporları görür
}
