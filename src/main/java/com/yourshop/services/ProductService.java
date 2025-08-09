package com.yourshop.services;

import com.yourshop.dto.product.ProductRequest;
import com.yourshop.dto.product.ProductResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;

public interface ProductService {
    ProductResponse create(ProductRequest request);
    ProductResponse get(Long id);
    ProductResponse update(Long id, ProductRequest request);
    void delete(Long id);
    Page<ProductResponse> search(String q, Long categoryId, BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);
}