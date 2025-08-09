package com.yourshop.dto.payment;

import com.yourshop.enums.PaymentProvider;
import lombok.Data;

@Data
public class PaymentRequest {
    private Long orderId;
    private PaymentProvider provider;
}