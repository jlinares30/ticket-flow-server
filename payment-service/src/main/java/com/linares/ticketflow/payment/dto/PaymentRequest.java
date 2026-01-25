package com.linares.ticketflow.payment.dto;

import lombok.Data;

@Data
public class PaymentRequest {
    private String productName;
    private Long amount;
    private String currency;
}
