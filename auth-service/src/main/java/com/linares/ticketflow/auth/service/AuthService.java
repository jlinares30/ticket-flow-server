package com.linares.ticketflow.auth.service;

import com.linares.ticketflow.auth.dto.AuthResponse;
import com.linares.ticketflow.auth.dto.RegisterRequest;

public interface AuthService {
    AuthResponse register(RegisterRequest user);
    AuthResponse login(RegisterRequest request);
    AuthResponse findByUsername(String username);
    void upgradeToPremium(String username);
}
