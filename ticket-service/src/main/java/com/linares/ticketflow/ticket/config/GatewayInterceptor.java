package com.linares.ticketflow.ticket.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class GatewayInterceptor implements HandlerInterceptor {

    @Value("${GATEWAY_TOKEN:token-por-defecto-desarrollo}")
    private String validToken;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String token = request.getHeader("X-Gateway-Token");
        if (token == null) {
            token = request.getHeader("x-gateway-token");
        }

        if (validToken.equals(token)) {
            return true;
        }

        // Si llegamos aquí, imprimimos para saber por qué falló
        System.out.println("ACCESO DENEGADO: No se recibió el token de seguridad del Gateway.");
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        return false;
    }
}
