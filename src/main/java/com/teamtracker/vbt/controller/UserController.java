package com.teamtracker.vbt.controller;

import com.teamtracker.vbt.dto.request.UserRequest;
import com.teamtracker.vbt.dto.response.UserResponse;
import com.teamtracker.vbt.mapper.UserMapper;
import com.teamtracker.vbt.model.User;
import com.teamtracker.vbt.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Kullanıcı yönetimi uçları. Listeleme/görme herkese açıktır (atama dropdown'ları için);
// oluşturma/güncelleme/silme ise yalnızca PROJECT_MANAGER'a aittir (@PreAuthorize).
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;

    public UserController(UserService userService, UserMapper userMapper) {
        this.userService = userService;
        this.userMapper = userMapper;
    }

    @GetMapping
    public List<UserResponse> getAllUsers() {
        return userService.getAllUsers().stream()
                .map(userMapper::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public UserResponse getUserById(@PathVariable Long id) {
        return userMapper.toResponse(userService.getUserById(id));
    }

    // Kullanici olusturma yalnizca PM'e aittir. Rolu de PM burada atar;
    // olusturulan kullanici sadece login olur, rolu hazir gelir.
    @PreAuthorize("hasRole('PROJECT_MANAGER')")
    @PostMapping
    public UserResponse createUser(@Valid @RequestBody UserRequest request) {
        User user = userMapper.toEntity(request);
        return userMapper.toResponse(userService.createUser(user));
    }

    @PreAuthorize("hasRole('PROJECT_MANAGER')")
    @PutMapping("/{id}")
    public UserResponse updateUser(@PathVariable Long id, @Valid @RequestBody UserRequest request) {
        User user = userMapper.toEntity(request);
        return userMapper.toResponse(userService.updateUser(id, user));
    }

    @PreAuthorize("hasRole('PROJECT_MANAGER')")
    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
    }
}
