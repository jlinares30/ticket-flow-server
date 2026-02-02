package com.linares.ticketflow.auth.controller;

import com.linares.ticketflow.auth.dto.AuthResponse;
import com.linares.ticketflow.auth.dto.RegisterRequest;
import com.linares.ticketflow.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest user) {
        return ResponseEntity.ok(authService.register(user));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody RegisterRequest request){
        return ResponseEntity.ok(authService.login(request));
    }

    @PutMapping("/upgrade/{username}")
    public ResponseEntity<String> upgradeUser(@PathVariable String username,
                                              @RequestHeader(value = "X-Internal-Secret", required = false) String secret) {
        String validSecret = "mi_clave_secreta_2026";

        if (secret == null || !secret.equals(validSecret)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Acceso denegado: Secreto inválido");
        }
        // Aquí buscas al usuario en la BD y cambias su rol a 'PREMIUM'
        authService.upgradeToPremium(username);
        return ResponseEntity.ok("Usuario actualizado a Premium");
    }

    @GetMapping("/profile/{username}")
    public ResponseEntity<?> getUserProfile(@PathVariable String username) {
        // Busca al usuario en la BD para traer el rol real y actual
        return ResponseEntity.ok(authService.findByUsername(username));
    }
}
