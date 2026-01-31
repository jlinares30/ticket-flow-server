package com.linares.ticketflow.gateway.config;

import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
public class CorsPostProcessor implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, org.springframework.cloud.gateway.filter.GatewayFilterChain chain) {
        return chain.filter(exchange).then(Mono.fromRunnable(() -> {
            HttpHeaders headers = exchange.getResponse().getHeaders();

            // 1. Limpiar duplicados de Allow-Origin
            dedupeHeader(headers, HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN);

            // 2. Limpiar duplicados de Allow-Credentials (el error actual)
            dedupeHeader(headers, HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS);
        }));
    }

    private void dedupeHeader(HttpHeaders headers, String headerName) {
        List<String> values = headers.get(headerName);
        if (values != null && values.size() > 1) {
            // Forzamos a que solo quede el primer valor ('true' o el origen)
            headers.set(headerName, values.get(0));
        }
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE; // Ejecutar al final de todo
    }
}