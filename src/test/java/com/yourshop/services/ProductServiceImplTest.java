package com.yourshop.services;

import com.yourshop.dto.product.ProductRequest;
import com.yourshop.entities.Category;
import com.yourshop.entities.Product;
import com.yourshop.mappers.ProductMapper;
import com.yourshop.repositories.CategoryRepository;
import com.yourshop.repositories.ProductRepository;
import com.yourshop.repositories.VendorRepository;
import com.yourshop.services.impl.ProductServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class ProductServiceImplTest {

    private ProductRepository productRepository;
    private CategoryRepository categoryRepository;
    private VendorRepository vendorRepository;
    private ProductMapper productMapper;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productRepository = mock(ProductRepository.class);
        categoryRepository = mock(CategoryRepository.class);
        vendorRepository = mock(VendorRepository.class);
        productMapper = mock(ProductMapper.class);
        productService = new ProductServiceImpl(productRepository, categoryRepository, vendorRepository, productMapper);
    }

    @Test
    void create_product_success() {
        ProductRequest req = new ProductRequest();
        req.setName("Phone");
        req.setSku("SKU123");
        req.setPrice(BigDecimal.valueOf(1000));
        req.setStockQuantity(10);
        req.setCategoryId(1L);
        when(productRepository.existsBySku("SKU123")).thenReturn(false);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(Category.builder().id(1L).name("Electronics").build()));
        Product product = new Product();
        when(productMapper.toEntity(any())).thenReturn(product);
        when(productRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(productMapper.toResponse(any())).thenReturn(null);
        var resp = productService.create(req);
        assertNull(resp);
        verify(productRepository, times(1)).save(any());
    }
}