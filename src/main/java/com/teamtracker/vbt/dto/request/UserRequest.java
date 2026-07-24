package com.teamtracker.vbt.dto.request;

import com.teamtracker.vbt.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserRequest {

    @NotBlank
    private String name;

    @NotBlank
    @Email
    private String email;

    // Olusturmada zorunlu, guncellemede opsiyonel (bos birakilirsa parola degismez).
    // Dogrulama servis katmaninda yapilir. Duz metin gelir, kaydederken hash'lenir.
    private String password;

    @NotNull
    private Role role;
}
