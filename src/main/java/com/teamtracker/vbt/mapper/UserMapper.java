package com.teamtracker.vbt.mapper;

import com.teamtracker.vbt.dto.request.UserRequest;
import com.teamtracker.vbt.dto.response.UserResponse;
import com.teamtracker.vbt.model.Project;
import com.teamtracker.vbt.model.User;
import org.springframework.stereotype.Component;

import java.util.List;

// UserRequest <-> User <-> UserResponse dönüşümleri. Parola hash'leme burada YAPILMAZ;
// düz metin geçirilir, hash'leme UserService'te olur. Response'ta üye olunan projeler düzleştirilir.
@Component
public class UserMapper {

    public User toEntity(UserRequest req) {
        User user = new User();
        user.setName(req.getName());
        user.setEmail(req.getEmail());
        // Duz metin parola; hash'leme UserService'te yapilir
        user.setPassword(req.getPassword());
        user.setRole(req.getRole());
        return user;
    }

    public UserResponse toResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                // Uye oldugu projeler; hicbir projede degilse bos liste
                .projectNames(user.getProjects() == null ? List.of()
                        : user.getProjects().stream().map(Project::getName).toList())
                .build();
    }
}
