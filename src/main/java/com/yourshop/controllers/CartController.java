package com.yourshop.controllers;

import com.yourshop.api.ApiResponse;
import com.yourshop.dto.cart.AddCartItemRequest;
import com.yourshop.dto.cart.CartResponse;
import com.yourshop.dto.cart.UpdateCartItemRequest;
import com.yourshop.services.CartService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public ApiResponse<CartResponse> get() {
        return ApiResponse.ok(cartService.getMyCart());
    }

    @PostMapping("/items")
    public ApiResponse<CartResponse> add(@Valid @RequestBody AddCartItemRequest request) {
        return ApiResponse.ok(cartService.addItem(request));
    }

    @PutMapping("/items")
    public ApiResponse<CartResponse> update(@Valid @RequestBody UpdateCartItemRequest request) {
        return ApiResponse.ok(cartService.updateItem(request));
    }

    @DeleteMapping("/items/{itemId}")
    public ApiResponse<CartResponse> remove(@PathVariable Long itemId) {
        return ApiResponse.ok(cartService.removeItem(itemId));
    }
}