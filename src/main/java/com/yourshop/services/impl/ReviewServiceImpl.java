package com.yourshop.services.impl;

import com.yourshop.dto.review.ReviewRequest;
import com.yourshop.dto.review.ReviewResponse;
import com.yourshop.entities.Product;
import com.yourshop.entities.Review;
import com.yourshop.entities.User;
import com.yourshop.exceptions.BadRequestException;
import com.yourshop.exceptions.ResourceNotFoundException;
import com.yourshop.mappers.ReviewMapper;
import com.yourshop.repositories.ProductRepository;
import com.yourshop.repositories.ReviewRepository;
import com.yourshop.repositories.UserRepository;
import com.yourshop.services.ReviewService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final ReviewMapper reviewMapper;

    public ReviewServiceImpl(ReviewRepository reviewRepository, ProductRepository productRepository, UserRepository userRepository, ReviewMapper reviewMapper) {
        this.reviewRepository = reviewRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.reviewMapper = reviewMapper;
    }

    private User currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UserDetails ud)) throw new BadRequestException("Unauthenticated");
        return userRepository.findByEmail(ud.getUsername()).orElseThrow(() -> new BadRequestException("User not found"));
    }

    @Override
    @Transactional
    public ReviewResponse add(ReviewRequest request) {
        Product product = productRepository.findById(request.getProductId()).orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        User user = currentUser();
        Review review = Review.builder()
                .product(product)
                .user(user)
                .rating(request.getRating())
                .title(request.getTitle())
                .body(request.getBody())
                .approved(false)
                .build();
        review = reviewRepository.save(review);
        return reviewMapper.toResponse(review);
    }

    @Override
    public Page<ReviewResponse> listForProduct(Long productId, Pageable pageable) {
        Product product = productRepository.findById(productId).orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        return reviewRepository.findByProductAndApprovedIsTrue(product, pageable).map(reviewMapper::toResponse);
    }

    @Override
    @Transactional
    public ReviewResponse approve(Long reviewId) {
        Review review = reviewRepository.findById(reviewId).orElseThrow(() -> new ResourceNotFoundException("Review not found"));
        review.setApproved(true);
        review = reviewRepository.save(review);
        // recompute avgRating using approved reviews
        Product product = review.getProduct();
        var approvedReviews = reviewRepository.findByProductAndApprovedIsTrue(product, Pageable.unpaged()).getContent();
        double avg = approvedReviews.stream().mapToInt(Review::getRating).average().orElse(0.0);
        product.setAvgRating(avg);
        productRepository.save(product);
        return reviewMapper.toResponse(review);
    }
}