package com.yourshop.services.impl;

import com.yourshop.dto.category.CategoryRequest;
import com.yourshop.dto.category.CategoryResponse;
import com.yourshop.entities.Category;
import com.yourshop.exceptions.ResourceNotFoundException;
import com.yourshop.mappers.CategoryMapper;
import com.yourshop.repositories.CategoryRepository;
import com.yourshop.services.CategoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    public CategoryServiceImpl(CategoryRepository categoryRepository, CategoryMapper categoryMapper) {
        this.categoryRepository = categoryRepository;
        this.categoryMapper = categoryMapper;
    }

    @Override
    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        Category category = categoryMapper.toEntity(request);
        return categoryMapper.toResponse(categoryRepository.save(category));
    }

    @Override
    public CategoryResponse get(Long id) {
        Category category = categoryRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        return categoryMapper.toResponse(category);
    }

    @Override
    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = categoryRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        category.setName(request.getName());
        category.setDescription(request.getDescription());
        category.setParentId(request.getParentId());
        return categoryMapper.toResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!categoryRepository.existsById(id)) throw new ResourceNotFoundException("Category not found");
        categoryRepository.deleteById(id);
    }

    @Override
    public List<CategoryResponse> list() {
        return categoryRepository.findAll().stream().map(categoryMapper::toResponse).collect(Collectors.toList());
    }

    @Override
    public List<CategoryResponse> tree() {
        List<Category> all = categoryRepository.findAll();
        Map<Long, List<CategoryResponse>> children = new HashMap<>();
        List<CategoryResponse> responses = all.stream().map(categoryMapper::toResponse).toList();
        for (CategoryResponse cr : responses) {
            children.computeIfAbsent(cr.getParentId(), k -> new ArrayList<>()).add(cr);
        }
        // return roots with children flattened order for simplicity
        return children.getOrDefault(null, List.of());
    }
}