package com.linares.ticketflow.auth.config; // Ajusta según el servicio

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final GatewayInterceptor gatewayInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Registra el interceptor para que actúe en todas las rutas del servicio
        registry.addInterceptor(gatewayInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/api/v1/auth/register", "/api/v1/auth/login","/api/v1/auth/profile/**");
    }
}