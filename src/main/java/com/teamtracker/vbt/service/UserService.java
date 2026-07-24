package com.teamtracker.vbt.service;

import com.teamtracker.vbt.exception.BadRequestException;
import com.teamtracker.vbt.exception.NotFoundException;
import com.teamtracker.vbt.model.User;
import com.teamtracker.vbt.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

// Kullanıcı iş kuralları: oluşturma/güncellemede parolayı BCrypt ile hash'ler,
// güncellemede parola yalnızca yeni değer gelirse değişir. Yetki (PM) kontrolü controller'da.
@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found: " + id));
    }

    public User createUser(User user) {
        if (user.getPassword() == null || user.getPassword().isBlank()) {
            throw new BadRequestException("Parola zorunludur");
        }
        // Duz metin parolayi hash'leyerek sakla
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    public User updateUser(Long id, User user) {
        User existing = getUserById(id);
        existing.setName(user.getName());
        existing.setEmail(user.getEmail());
        existing.setRole(user.getRole());
        // Parola yalnizca yeni bir deger gelirse degistirilir
        if (user.getPassword() != null && !user.getPassword().isBlank()) {
            existing.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        return userRepository.save(existing);
    }

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }
}
