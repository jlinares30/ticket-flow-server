package com.linares.ticketflow.auth.config;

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
        String gatewayToken = request.getHeader("X-Gateway-Token");
        if (validToken.equals(gatewayToken)) {
            return true;
        }
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        return false;
    }
}
