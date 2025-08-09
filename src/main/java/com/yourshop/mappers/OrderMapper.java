package com.yourshop.mappers;

import com.yourshop.dto.order.OrderItemResponse;
import com.yourshop.dto.order.OrderResponse;
import com.yourshop.entities.Order;
import com.yourshop.entities.OrderItem;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(source = "user.id", target = "userId")
    OrderResponse toResponse(Order order);

    @Mapping(source = "product.id", target = "productId")
    @Mapping(source = "product.name", target = "productName")
    OrderItemResponse toItemResponse(OrderItem item);
}