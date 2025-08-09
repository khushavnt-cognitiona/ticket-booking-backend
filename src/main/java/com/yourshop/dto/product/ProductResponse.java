package com.yourshop.dto.product;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
public class ProductResponse {
    private Long id;
    private String name;
    private String sku;
    private String description;
    private BigDecimal price;
    private BigDecimal discountPrice;
    private Integer stockQuantity;
    private List<String> images;
    private Long categoryId;
    private Long vendorId;
    private Map<String, Object> attributes;
    private Double avgRating;
}