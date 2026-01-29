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
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Slf4j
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
        log.info("Iniciando creación de sesión de pago para el usuario: {}", username);
        String url = paymentService.createCheckoutSession(request, username);
        log.info("Sesión de pago creada exitosamente. URL: {}", url);
        Map<String, String> response = new HashMap<>();
        response.put("url", url);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/webhook")
    public ResponseEntity<String> handleStripeWebhook(
            @RequestBody String payload,
            @RequestHeader("Stripe-Signature") String sigHeader) {

        log.info("Recibido webhook de Stripe. Signature: {}", sigHeader);

        try {
            Event event = Webhook.constructEvent(payload, sigHeader, endpointSecret);
            log.info("Evento de Stripe verificado correctamente. Tipo: {}", event.getType());

            // Si el pago fue exitoso
            if ("checkout.session.completed".equals(event.getType())) {
                try {
                    log.info("Procesando evento checkout.session.completed");
                    // 1. Obtenemos el objeto crudo como un mapa o JSON
                    EventDataObjectDeserializer dataObjectDeserializer = event.getDataObjectDeserializer();

                    Session session;
                    if (dataObjectDeserializer.getObject().isPresent()) {
                        session = (Session) dataObjectDeserializer.getObject().get();
                        log.debug("Sesión obtenida mediante deserializador estándar");
                    } else {
                        // 2. FORZAR DESERIALIZACIÓN (Si la anterior falló)
                        // Esto usa el modelo interno de Stripe para parsear el JSON manualmente
                        log.warn("Deserializador estándar falló, intentando obtener objeto crudo");
                        session = (Session) event.getData().getObject();
                    }

                    // 3. Validación y Proceso
                    if (session != null) {
                        String username = session.getMetadata().get("username") !=null ?
                                session.getMetadata().get("username") : "Usuario no proporcionado";

                        String customerEmail = session.getCustomerDetails() != null ?
                                session.getCustomerDetails().getEmail() : "Email no proporcionado";

                        log.info("Datos de sesión recuperados - Usuario: {}, Email: {}", username, customerEmail);

                        try {
                            log.info("Intentando actualizar rol de usuario en Auth Service...");
                            String gatewayToken = "MiSecretoSuperSeguro123";
                            authClient.upgradeUser(username, internalSecret, gatewayToken); // ¡Aquí se conectan los servicios!
                            log.info("✅ Rol de usuario actualizado exitosamente en Auth Service");
                        } catch (Exception e) {
                            log.error("❌ Error al llamar a Auth Service para actualizar usuario: {}", e.getMessage(), e);
                        }

                        try {
                            log.info("Intentando enviar notificación de pago...");
                            notificationClient.sendPaymentNotification(username);
                            log.info("✅ Notificación de pago enviada exitosamente");
                        } catch (Exception e) {
                            log.error("❌ Error al llamar a Notification Service: {}", e.getMessage(), e);
                        }

                        log.info("✅ PAGO CONFIRMADO: {}", username);
                        log.info("💰 Monto: {} {}", session.getAmountTotal() / 100, session.getCurrency());
                    } else {
                        log.error("La sesión es nula después de la deserialización");
                    }

                } catch (Exception e) {
                    log.error("❌ Error procesando webhook: {}", e.getMessage(), e);
                    return ResponseEntity.ok("Evento recibido con error interno");
                }
            } else {
                log.debug("Evento ignorado: {}", event.getType());
            }

            return ResponseEntity.ok("Evento recibido");
        } catch (SignatureVerificationException e) {
            log.error("Firma de webhook inválida: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Firma inválida");
        } catch (Exception e) {
            log.error("Error inesperado en webhook: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error interno");
        }
    }
}
