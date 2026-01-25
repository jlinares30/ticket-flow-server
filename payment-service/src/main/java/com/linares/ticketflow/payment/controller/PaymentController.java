package com.linares.ticketflow.payment.controller;

import com.linares.ticketflow.payment.client.AuthClient;
import com.linares.ticketflow.payment.dto.PaymentRequest;
import com.linares.ticketflow.payment.service.PaymentService;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import lombok.RequiredArgsConstructor;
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
    private final AuthClient authClient;

    @PostMapping("/create-session")
    public ResponseEntity<Map<String, String>> createSession(@RequestBody PaymentRequest request) throws StripeException {
        String url = paymentService.createCheckoutSession(request);
        Map<String, String> response = new HashMap<>();
        response.put("url", url);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/webhook")
    public ResponseEntity<String> handleStripeWebhook(
            @RequestBody String payload,
            @RequestHeader("Stripe-Signature") String sigHeader) {

        // Esta es la llave secreta del Webhook (diferente a la Secret Key)
        String endpointSecret = "whsec_8eefe0b518ff2818acfde60dca01eafe3f8cc706b44b5c846eb36fd7c57f8935";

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
                        String customerEmail = session.getCustomerDetails() != null ?
                                session.getCustomerDetails().getEmail() : "Email no proporcionado";

                        authClient.upgradeUser(customerEmail); // ¡Aquí se conectan los servicios!

                        System.out.println("✅ Rol de usuario actualizado en Auth Service");
                        System.out.println("✅ PAGO CONFIRMADO: " + customerEmail);
                        System.out.println("💰 Monto: " + session.getAmountTotal() / 100 + " " + session.getCurrency());
                    }

                } catch (Exception e) {
                    System.err.println("❌ Error interno: " + e.getMessage());
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
                }
            }

            return ResponseEntity.ok("Evento recibido");
        } catch (SignatureVerificationException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Firma inválida");
        }
    }
}
