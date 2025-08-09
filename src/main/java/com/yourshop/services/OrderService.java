package com.yourshop.services;

import com.yourshop.dto.order.CreateOrderRequest;
import com.yourshop.dto.order.OrderResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OrderService {
    OrderResponse createFromCart(CreateOrderRequest request);
    OrderResponse get(Long id);
    Page<OrderResponse> myOrders(Pageable pageable);
    Page<OrderResponse> allOrders(Pageable pageable);
    OrderResponse updateStatus(Long id, String status);
}