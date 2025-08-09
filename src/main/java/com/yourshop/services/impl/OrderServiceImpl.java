package com.yourshop.services.impl;

import com.yourshop.dto.order.CreateOrderRequest;
import com.yourshop.dto.order.OrderResponse;
import com.yourshop.entities.*;
import com.yourshop.enums.OrderStatus;
import com.yourshop.exceptions.BadRequestException;
import com.yourshop.exceptions.ResourceNotFoundException;
import com.yourshop.mappers.OrderMapper;
import com.yourshop.repositories.CartRepository;
import com.yourshop.repositories.OrderRepository;
import com.yourshop.repositories.UserRepository;
import com.yourshop.services.OrderService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final OrderMapper orderMapper;

    public OrderServiceImpl(OrderRepository orderRepository, CartRepository cartRepository, UserRepository userRepository, OrderMapper orderMapper) {
        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.userRepository = userRepository;
        this.orderMapper = orderMapper;
    }

    private User currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UserDetails ud)) throw new BadRequestException("Unauthenticated");
        return userRepository.findByEmail(ud.getUsername()).orElseThrow(() -> new BadRequestException("User not found"));
    }

    @Override
    @Transactional
    public OrderResponse createFromCart(CreateOrderRequest request) {
        User user = currentUser();
        Cart cart = cartRepository.findByUser(user).orElseThrow(() -> new BadRequestException("Cart is empty"));
        if (cart.getItems().isEmpty()) throw new BadRequestException("Cart is empty");
        // validate stock
        for (CartItem ci : cart.getItems()) {
            if (ci.getQuantity() > ci.getProduct().getStockQuantity()) {
                throw new BadRequestException("Insufficient stock for product " + ci.getProduct().getName());
            }
        }
        Order order = Order.builder()
                .orderNumber(UUID.randomUUID().toString())
                .user(user)
                .status(OrderStatus.PENDING)
                .shippingAddress(request.getShippingAddress())
                .totalAmount(cart.getItems().stream().map(CartItem::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add))
                .build();
        for (CartItem ci : cart.getItems()) {
            OrderItem oi = OrderItem.builder()
                    .order(order)
                    .product(ci.getProduct())
                    .quantity(ci.getQuantity())
                    .priceAtPurchase(ci.getPriceSnapshot())
                    .build();
            order.getItems().add(oi);
            // decrement stock
            Product p = ci.getProduct();
            p.setStockQuantity(p.getStockQuantity() - ci.getQuantity());
        }
        order = orderRepository.save(order);
        // cleanup cart
        cart.getItems().clear();
        cartRepository.save(cart);
        return orderMapper.toResponse(order);
    }

    @Override
    public OrderResponse get(Long id) {
        Order order = orderRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        return orderMapper.toResponse(order);
    }

    @Override
    public Page<OrderResponse> myOrders(Pageable pageable) {
        User user = currentUser();
        return orderRepository.findByUser(user, pageable).map(orderMapper::toResponse);
    }

    @Override
    public Page<OrderResponse> allOrders(Pageable pageable) {
        return orderRepository.findAll(pageable).map(orderMapper::toResponse);
    }

    @Override
    @Transactional
    public OrderResponse updateStatus(Long id, String status) {
        Order order = orderRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        order.setStatus(OrderStatus.valueOf(status));
        return orderMapper.toResponse(orderRepository.save(order));
    }
}