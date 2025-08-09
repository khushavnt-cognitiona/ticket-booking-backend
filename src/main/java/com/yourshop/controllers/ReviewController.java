package com.yourshop.controllers;

import com.yourshop.api.ApiResponse;
import com.yourshop.dto.review.ReviewRequest;
import com.yourshop.dto.review.ReviewResponse;
import com.yourshop.services.ReviewService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping
    public ApiResponse<ReviewResponse> add(@Valid @RequestBody ReviewRequest request) {
        return ApiResponse.ok(reviewService.add(request));
    }

    @GetMapping("/product/{productId}")
    public ApiResponse<Page<ReviewResponse>> listForProduct(@PathVariable Long productId,
                                                            @RequestParam(defaultValue = "0") int page,
                                                            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ApiResponse.ok(reviewService.listForProduct(productId, pageable));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<ReviewResponse> approve(@PathVariable Long id) {
        return ApiResponse.ok(reviewService.approve(id));
    }
}