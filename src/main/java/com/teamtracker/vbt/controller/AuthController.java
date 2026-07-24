package com.teamtracker.vbt.controller;

import com.teamtracker.vbt.dto.request.LoginRequest;
import com.teamtracker.vbt.dto.response.AuthResponse;
import com.teamtracker.vbt.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Auth", description = "Giris islemleri (JWT)")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // Kendiliginden kayit (self-register) yoktur. Kullanicilari yalnizca PM,
    // /api/users uzerinden olusturur ve rol atar; kullanici sadece login olur.
    @Operation(summary = "Giris yap", description = "Email + parola dogrular ve JWT doner")
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
