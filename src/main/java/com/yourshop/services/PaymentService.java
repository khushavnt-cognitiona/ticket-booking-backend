package com.yourshop.services;

import com.yourshop.dto.payment.PaymentRequest;
import com.yourshop.dto.payment.PaymentResponse;

public interface PaymentService {
    PaymentResponse initiate(PaymentRequest request);
    void webhook(String provider, String payload);
}