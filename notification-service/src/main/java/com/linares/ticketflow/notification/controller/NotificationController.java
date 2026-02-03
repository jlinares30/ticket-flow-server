package com.linares.ticketflow.notification.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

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

    @PostMapping("/api/v1/notifications/send/{username}")
    public void sendNotification(@PathVariable String username, @RequestBody String message) {
        // Envía el mensaje dinámico al tópico del usuario
        messagingTemplate.convertAndSend("/topic/payments/" + username, message);
    }
}
