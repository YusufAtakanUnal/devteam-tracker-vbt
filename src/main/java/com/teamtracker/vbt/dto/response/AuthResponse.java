package com.teamtracker.vbt.dto.response;

import com.teamtracker.vbt.model.Role;
import lombok.Builder;
import lombok.Getter;

// Basarili giris/kayit sonrasi doner: token + giris yapan kullanicinin ozeti
@Getter
@Builder
public class AuthResponse {

    private String token;
    private Long id;
    private String name;
    private String email;
    private Role role;
}
