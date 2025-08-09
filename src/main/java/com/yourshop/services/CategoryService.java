package com.yourshop.services;

import com.yourshop.dto.category.CategoryRequest;
import com.yourshop.dto.category.CategoryResponse;

import java.util.List;

public interface CategoryService {
    CategoryResponse create(CategoryRequest request);
    CategoryResponse get(Long id);
    CategoryResponse update(Long id, CategoryRequest request);
    void delete(Long id);
    List<CategoryResponse> list();
    List<CategoryResponse> tree();
}