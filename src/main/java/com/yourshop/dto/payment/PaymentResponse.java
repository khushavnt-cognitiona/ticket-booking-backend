package com.yourshop.dto.payment;

import com.yourshop.enums.PaymentProvider;
import com.yourshop.enums.PaymentStatus;
import lombok.Data;

@Data
public class PaymentResponse {
    private Long id;
    private Long orderId;
    private PaymentProvider provider;
    private PaymentStatus status;
    private String transactionId;
}