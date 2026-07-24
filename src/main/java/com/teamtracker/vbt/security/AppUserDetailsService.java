package com.teamtracker.vbt.security;

import com.teamtracker.vbt.model.User;
import com.teamtracker.vbt.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

// Email'e gore kullaniciyi yukleyip Spring Security'ye UserDetails olarak verir.
@Service
public class AppUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public AppUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new UsernameNotFoundException("Kullanici bulunamadi: " + email);
        }
        return new AppUserDetails(user);
    }
}
