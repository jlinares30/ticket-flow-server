package com.linares.ticketflow.payment.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

@FeignClient(name = "auth-service")
public interface AuthClient {

    @PutMapping("/api/v1/auth/upgrade/{username}")
    void upgradeUser(@PathVariable("username") String username);
}
