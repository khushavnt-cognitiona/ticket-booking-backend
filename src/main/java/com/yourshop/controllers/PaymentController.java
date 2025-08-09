package com.yourshop.controllers;

import com.yourshop.api.ApiResponse;
import com.yourshop.dto.payment.PaymentRequest;
import com.yourshop.dto.payment.PaymentResponse;
import com.yourshop.services.PaymentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/initiate")
    public ApiResponse<PaymentResponse> initiate(@Valid @RequestBody PaymentRequest request) {
        return ApiResponse.ok(paymentService.initiate(request));
    }

    @PostMapping("/webhook/{provider}")
    public void webhook(@PathVariable String provider, @RequestBody String payload) {
        paymentService.webhook(provider, payload);
    }
}