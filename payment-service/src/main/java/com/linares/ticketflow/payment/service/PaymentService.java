package com.linares.ticketflow.payment.service;

import com.linares.ticketflow.payment.dto.PaymentRequest;
import com.stripe.exception.StripeException;

public interface PaymentService {
    String createCheckoutSession(PaymentRequest request, String username) throws StripeException;
}
