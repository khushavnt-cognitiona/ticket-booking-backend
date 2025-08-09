package com.yourshop.mappers;

import com.yourshop.dto.cart.CartItemResponse;
import com.yourshop.dto.cart.CartResponse;
import com.yourshop.entities.Cart;
import com.yourshop.entities.CartItem;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface CartMapper {

    @Mapping(source = "user.id", target = "userId")
    @Mapping(target = "total", expression = "java(cart.getTotal())")
    CartResponse toResponse(Cart cart);

    @Mapping(source = "product.id", target = "productId")
    @Mapping(source = "product.name", target = "productName")
    @Mapping(target = "subtotal", expression = "java(item.getSubtotal())")
    CartItemResponse toItemResponse(CartItem item);
}