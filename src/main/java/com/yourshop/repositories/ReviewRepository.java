package com.yourshop.repositories;

import com.yourshop.entities.Product;
import com.yourshop.entities.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    Page<Review> findByProductAndApprovedIsTrue(Product product, Pageable pageable);
}