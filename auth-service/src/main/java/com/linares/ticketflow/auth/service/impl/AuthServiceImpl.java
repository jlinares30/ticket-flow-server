package com.linares.ticketflow.auth.service.impl;

import com.linares.ticketflow.auth.dto.AuthResponse;
import com.linares.ticketflow.auth.dto.RegisterRequest;
import com.linares.ticketflow.auth.entity.Role;
import com.linares.ticketflow.auth.entity.User;
import com.linares.ticketflow.auth.repository.UserRepository;
import com.linares.ticketflow.auth.security.JwtService;
import com.linares.ticketflow.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    public AuthResponse register(RegisterRequest request) {
        // Create new user entity with encoded password
        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .build();

        // Persist user to PostgreSQL
        userRepository.save(user);

        // Generate real JWT token
        String jwtToken = jwtService.generateToken(user.getUsername());

        return AuthResponse.builder()
                .token(jwtToken)
                .username(user.getUsername())
                .message("User registered successfully")
                .build();
    }

    @Override
    public AuthResponse login(RegisterRequest request) {
        // Find user by username
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Check if password matches
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        // Generate real JWT token
        String jwtToken = jwtService.generateToken(user.getUsername());

        return AuthResponse.builder()
                .token(jwtToken)
                .username(user.getUsername())
                .role(user.getRole().toString())
                .message("Login Successful")
                .build();
        }

    @Override
    public void upgradeToPremium(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        if(user.getRole().equals(Role.ROLE_CLIENT)){
            user.setRole(Role.ROLE_CLIENT_PREMIUM);
        }else if(user.getRole().equals(Role.ROLE_TECHNICIAN)){
            user.setRole(Role.ROLE_TECHNICIAN_PREMIUM);
        }

        userRepository.save(user);
        System.out.println("⭐ Usuario " + username + " ahora es PREMIUM");
    }

    @Override
    public AuthResponse findByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        return AuthResponse.builder()
                .username(user.getUsername())
                .role(user.getRole().toString())
                .build();
    }

}