package com.teamtracker.vbt.config;

import com.teamtracker.vbt.model.Role;
import com.teamtracker.vbt.model.User;
import com.teamtracker.vbt.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// Self-register kaldirildigi icin sistemde hic kullanici yoksa kimse giris yapamaz.
// Bu seed, veritabani bosken ilk PROJECT_MANAGER hesabini olusturur.
// Ilk PM daha sonra /api/users uzerinden diger kullanicilari yaratir ve rol atar.
// Email/parola ortam degiskeninden verilebilir; verilmezse guvenli olmayan varsayilanlar kullanilir.
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.pm-email:pm@vbt.com}")
    private String pmEmail;

    @Value("${app.seed.pm-password:12345678}")
    private String pmPassword;

    @Value("${app.seed.pm-name:Proje Yoneticisi}")
    private String pmName;

    public DataSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // "DB bosken" degil, "bu PM hesabi yoksa" olustur: boylece eski veriler dursa bile
        // panele giris icin pm@gmail.com her zaman hazir olur. Varsa dokunma (parolayi ezme).
        if (userRepository.findByEmail(pmEmail) != null) {
            return;
        }
        User pm = new User();
        pm.setName(pmName);
        pm.setEmail(pmEmail);
        pm.setPassword(passwordEncoder.encode(pmPassword));
        pm.setRole(Role.PROJECT_MANAGER);
        userRepository.save(pm);
        log.warn("PROJECT_MANAGER olusturuldu -> email: {} / parola: {} (ilk giristen sonra degistirin)",
                pmEmail, pmPassword);
    }
}
