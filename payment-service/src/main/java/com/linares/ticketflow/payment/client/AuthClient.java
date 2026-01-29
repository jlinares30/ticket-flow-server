package com.linares.ticketflow.payment.client;

import com.linares.ticketflow.payment.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "auth-service")
public interface AuthClient {

    @PutMapping("/api/v1/auth/upgrade/{username}")
    void upgradeUser(@PathVariable("username") String username,
                @RequestHeader("X-Internal-Secret") String secret,
                     @RequestHeader("X-Gateway-Token") String gatewayToken

    );
}
