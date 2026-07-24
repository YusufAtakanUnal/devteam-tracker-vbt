package com.teamtracker.vbt;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * DevTrack — Takım & Görev Takip Sistemi.
 *
 * Uygulamanın giriş noktası (main). Spring Boot burayı çalıştırınca:
 *  - gömülü Tomcat 8080 portunda ayağa kalkar,
 *  - JPA/Hibernate veritabanı şemasını oluşturur/günceller,
 *  - Güvenlik filtreleri (JWT) ve REST uçları devreye girer,
 *  - DataSeeder ilk PROJECT_MANAGER hesabını (yoksa) oluşturur.
 */
@SpringBootApplication
public class VbtApplication {

	public static void main(String[] args) {
		SpringApplication.run(VbtApplication.class, args);
	}

}
