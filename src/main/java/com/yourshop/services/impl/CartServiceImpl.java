package com.yourshop.services.impl;

import com.yourshop.dto.cart.AddCartItemRequest;
import com.yourshop.dto.cart.CartResponse;
import com.yourshop.dto.cart.UpdateCartItemRequest;
import com.yourshop.entities.*;
import com.yourshop.exceptions.BadRequestException;
import com.yourshop.exceptions.ResourceNotFoundException;
import com.yourshop.mappers.CartMapper;
import com.yourshop.repositories.CartRepository;
import com.yourshop.repositories.ProductRepository;
import com.yourshop.repositories.UserRepository;
import com.yourshop.services.CartService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final CartMapper cartMapper;

    public CartServiceImpl(CartRepository cartRepository, UserRepository userRepository, ProductRepository productRepository, CartMapper cartMapper) {
        this.cartRepository = cartRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.cartMapper = cartMapper;
    }

    private User currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UserDetails ud)) throw new BadRequestException("Unauthenticated");
        return userRepository.findByEmail(ud.getUsername()).orElseThrow(() -> new BadRequestException("User not found"));
    }

    private Cart getOrCreateCart(User user) {
        return cartRepository.findByUser(user).orElseGet(() -> {
            Cart c = Cart.builder().user(user).build();
            return cartRepository.save(c);
        });
    }

    @Override
    public CartResponse getMyCart() {
        User user = currentUser();
        Cart cart = getOrCreateCart(user);
        return cartMapper.toResponse(cart);
    }

    @Override
    @Transactional
    public CartResponse addItem(AddCartItemRequest request) {
        User user = currentUser();
        Cart cart = getOrCreateCart(user);
        Product product = productRepository.findById(request.getProductId()).orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        if (request.getQuantity() > product.getStockQuantity()) throw new BadRequestException("Insufficient stock");
        CartItem item = cart.getItems().stream().filter(i -> i.getProduct().getId().equals(product.getId())).findFirst().orElse(null);
        if (item == null) {
            item = CartItem.builder()
                    .cart(cart)
                    .product(product)
                    .quantity(request.getQuantity())
                    .priceSnapshot(product.getDiscountPrice() != null ? product.getDiscountPrice() : product.getPrice())
                    .build();
            cart.getItems().add(item);
        } else {
            item.setQuantity(item.getQuantity() + request.getQuantity());
        }
        cart = cartRepository.save(cart);
        return cartMapper.toResponse(cart);
    }

    @Override
    @Transactional
    public CartResponse updateItem(UpdateCartItemRequest request) {
        User user = currentUser();
        Cart cart = getOrCreateCart(user);
        CartItem item = cart.getItems().stream().filter(i -> i.getId().equals(request.getItemId())).findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Item not found"));
        if (request.getQuantity() <= 0) throw new BadRequestException("Quantity must be positive");
        if (request.getQuantity() > item.getProduct().getStockQuantity()) throw new BadRequestException("Insufficient stock");
        item.setQuantity(request.getQuantity());
        cart = cartRepository.save(cart);
        return cartMapper.toResponse(cart);
    }

    @Override
    @Transactional
    public CartResponse removeItem(Long itemId) {
        User user = currentUser();
        Cart cart = getOrCreateCart(user);
        boolean removed = cart.getItems().removeIf(i -> i.getId().equals(itemId));
        if (!removed) throw new ResourceNotFoundException("Item not found");
        cart = cartRepository.save(cart);
        return cartMapper.toResponse(cart);
    }

    @Override
    @Transactional
    public void clear() {
        User user = currentUser();
        Cart cart = getOrCreateCart(user);
        cart.getItems().clear();
        cartRepository.save(cart);
    }
}