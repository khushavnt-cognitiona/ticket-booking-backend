package com.yourshop.services.impl;

import com.yourshop.dto.payment.PaymentRequest;
import com.yourshop.dto.payment.PaymentResponse;
import com.yourshop.entities.Order;
import com.yourshop.entities.Payment;
import com.yourshop.enums.OrderStatus;
import com.yourshop.enums.PaymentStatus;
import com.yourshop.exceptions.ResourceNotFoundException;
import com.yourshop.mappers.PaymentMapper;
import com.yourshop.repositories.OrderRepository;
import com.yourshop.repositories.PaymentRepository;
import com.yourshop.services.PaymentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final PaymentMapper paymentMapper;

    public PaymentServiceImpl(PaymentRepository paymentRepository, OrderRepository orderRepository, PaymentMapper paymentMapper) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.paymentMapper = paymentMapper;
    }

    @Override
    @Transactional
    public PaymentResponse initiate(PaymentRequest request) {
        Order order = orderRepository.findById(request.getOrderId()).orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        Payment payment = Payment.builder()
                .order(order)
                .provider(request.getProvider())
                .status(PaymentStatus.INITIATED)
                .transactionId(UUID.randomUUID().toString())
                .build();
        payment = paymentRepository.save(payment);
        // simulate immediate success
        payment.setStatus(PaymentStatus.SUCCESS);
        payment = paymentRepository.save(payment);
        order.setStatus(OrderStatus.CONFIRMED);
        orderRepository.save(order);
        return paymentMapper.toResponse(payment);
    }

    @Override
    public void webhook(String provider, String payload) {
        // Simulated; in real implementation, verify signature and update payment status accordingly
    }
}