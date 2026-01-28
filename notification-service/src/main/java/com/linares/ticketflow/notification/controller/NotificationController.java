package com.linares.ticketflow.notification.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class NotificationController {

    private final SimpMessagingTemplate messagingTemplate;

    @PostMapping("/api/v1/notifications/payment-success/{username}")
    public void notifyPayment(@PathVariable String username) {
        // Enviamos la notificación al tópico que el usuario está escuchando
        messagingTemplate.convertAndSend("/topic/payments/" + username,
                "🎉 ¡Pago exitoso! Ya eres usuario PREMIUM.");
    }

    @GetMapping("/test-send/{username}")
    public void testSend(@PathVariable String username) {
        messagingTemplate.convertAndSend("/topic/payments/" + username, "Prueba manual de socket");
    }
}
