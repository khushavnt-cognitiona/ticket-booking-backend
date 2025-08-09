package com.yourshop.mappers;

import com.yourshop.dto.review.ReviewResponse;
import com.yourshop.entities.Review;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ReviewMapper {

    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "product.id", target = "productId")
    ReviewResponse toResponse(Review review);
}