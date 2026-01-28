package com.linares.ticketflow.payment.controller;

import com.linares.ticketflow.payment.client.AuthClient;
import com.linares.ticketflow.payment.client.NotificationClient;
import com.linares.ticketflow.payment.dto.PaymentRequest;
import com.linares.ticketflow.payment.service.PaymentService;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    private final NotificationClient notificationClient;
    private final AuthClient authClient;

    @Value("${stripe.webhook.secret}")
    private String endpointSecret;
    String internalSecret = "mi_clave_secreta_2026";

    @PostMapping("/create-session")
    public ResponseEntity<Map<String, String>> createSession(
            @RequestBody PaymentRequest request,
            @RequestHeader("X-User-Name") String username) throws StripeException {
        String url = paymentService.createCheckoutSession(request, username);
        Map<String, String> response = new HashMap<>();
        response.put("url", url);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/webhook")
    public ResponseEntity<String> handleStripeWebhook(
            @RequestBody String payload,
            @RequestHeader("Stripe-Signature") String sigHeader) {


        try {
            Event event = Webhook.constructEvent(payload, sigHeader, endpointSecret);

            // Si el pago fue exitoso
            if ("checkout.session.completed".equals(event.getType())) {
                try {
                    // 1. Obtenemos el objeto crudo como un mapa o JSON
                    EventDataObjectDeserializer dataObjectDeserializer = event.getDataObjectDeserializer();

                    Session session;
                    if (dataObjectDeserializer.getObject().isPresent()) {
                        session = (Session) dataObjectDeserializer.getObject().get();
                    } else {
                        // 2. FORZAR DESERIALIZACIÓN (Si la anterior falló)
                        // Esto usa el modelo interno de Stripe para parsear el JSON manualmente
                        session = (Session) event.getData().getObject();
                    }

                    // 3. Validación y Proceso
                    if (session != null) {
                        String username = session.getMetadata().get("username") !=null ?
                                session.getMetadata().get("username") : "Usuario no proporcionado";

                        String customerEmail = session.getCustomerDetails() != null ?
                                session.getCustomerDetails().getEmail() : "Email no proporcionado";

                        authClient.upgradeUser(username,internalSecret ); // ¡Aquí se conectan los servicios!

                        notificationClient.sendPaymentNotification(username);

                        System.out.println("✅ Rol de usuario actualizado en Auth Service");
                        System.out.println("✅ PAGO CONFIRMADO: " + username);
                        System.out.println("💰 Monto: " + session.getAmountTotal() / 100 + " " + session.getCurrency());
                    }

                } catch (Exception e) {
                    System.err.println("❌ Error procesando webhook: " + e.getMessage());
                    return ResponseEntity.ok("Evento recibido con error interno");
                }

            }

            return ResponseEntity.ok("Evento recibido");
        } catch (SignatureVerificationException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Firma inválida");
        }
    }
}
