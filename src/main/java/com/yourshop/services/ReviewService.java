package com.yourshop.services;

import com.yourshop.dto.review.ReviewRequest;
import com.yourshop.dto.review.ReviewResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ReviewService {
    ReviewResponse add(ReviewRequest request);
    Page<ReviewResponse> listForProduct(Long productId, Pageable pageable);
    ReviewResponse approve(Long reviewId);
}