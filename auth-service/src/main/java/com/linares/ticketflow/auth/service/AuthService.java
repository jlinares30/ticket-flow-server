package com.linares.ticketflow.auth.service;

import com.linares.ticketflow.auth.entity.User;

public interface AuthService {
    User register(User user);
    String login(String username, String password);
}
