package com.linares.ticketflow.auth.service.impl;

import com.linares.ticketflow.auth.entity.User;
import com.linares.ticketflow.auth.repository.UserRepository;
import com.linares.ticketflow.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public User register(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }
    @Override
    public String login(String username, String password) {
        return "Token-Temporal-JWT";
    }
}
