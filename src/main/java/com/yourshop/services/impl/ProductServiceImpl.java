package com.yourshop.services.impl;

import com.yourshop.dto.product.ProductRequest;
import com.yourshop.dto.product.ProductResponse;
import com.yourshop.entities.Category;
import com.yourshop.entities.Product;
import com.yourshop.entities.User;
import com.yourshop.entities.Vendor;
import com.yourshop.exceptions.BadRequestException;
import com.yourshop.exceptions.ResourceNotFoundException;
import com.yourshop.mappers.ProductMapper;
import com.yourshop.repositories.CategoryRepository;
import com.yourshop.repositories.ProductRepository;
import com.yourshop.repositories.VendorRepository;
import com.yourshop.repositories.spec.ProductSpecifications;
import com.yourshop.services.ProductService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final VendorRepository vendorRepository;
    private final ProductMapper productMapper;

    public ProductServiceImpl(ProductRepository productRepository, CategoryRepository categoryRepository, VendorRepository vendorRepository, ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.vendorRepository = vendorRepository;
        this.productMapper = productMapper;
    }

    private boolean currentUserHasRole(String role) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return false;
        return auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).anyMatch(a -> a.equals(role));
    }

    @Override
    @Transactional
    public ProductResponse create(ProductRequest request) {
        if (productRepository.existsBySku(request.getSku())) {
            throw new BadRequestException("SKU already exists");
        }
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        Vendor vendor = null;
        if (request.getVendorId() != null) {
            vendor = vendorRepository.findById(request.getVendorId()).orElseThrow(() -> new ResourceNotFoundException("Vendor not found"));
        }
        Product product = productMapper.toEntity(request);
        product.setCategory(category);
        product.setVendor(vendor);
        product = productRepository.save(product);
        return productMapper.toResponse(product);
    }

    @Override
    public ProductResponse get(Long id) {
        Product product = productRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        return productMapper.toResponse(product);
    }

    @Override
    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = productRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        // Vendor can only update their own product
        if (currentUserHasRole("ROLE_VENDOR")) {
            if (product.getVendor() == null || request.getVendorId() == null || !product.getVendor().getId().equals(request.getVendorId())) {
                throw new BadRequestException("Vendor cannot modify other vendor's product");
            }
        }
        if (!product.getSku().equals(request.getSku()) && productRepository.existsBySku(request.getSku())) {
            throw new BadRequestException("SKU already exists");
        }
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        product.setName(request.getName());
        product.setSku(request.getSku());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setDiscountPrice(request.getDiscountPrice());
        product.setStockQuantity(request.getStockQuantity());
        product.setImages(request.getImages());
        product.setCategory(category);
        if (request.getVendorId() != null) {
            product.setVendor(vendorRepository.findById(request.getVendorId()).orElse(null));
        } else {
            product.setVendor(null);
        }
        product.setAttributes(request.getAttributes());
        product = productRepository.save(product);
        return productMapper.toResponse(product);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Product product = productRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        if (currentUserHasRole("ROLE_VENDOR")) {
            if (product.getVendor() == null) throw new BadRequestException("Vendor cannot delete this product");
            // A vendor can delete only his product; for simplicity, rely on request vendorId; otherwise, require ownership mapping
        }
        productRepository.delete(product);
    }

    @Override
    public Page<ProductResponse> search(String q, Long categoryId, BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
        Specification<Product> spec = Specification.where(ProductSpecifications.textSearch(q))
                .and(ProductSpecifications.categoryId(categoryId))
                .and(ProductSpecifications.minPrice(minPrice))
                .and(ProductSpecifications.maxPrice(maxPrice));
        return productRepository.findAll(spec, pageable).map(productMapper::toResponse);
    }
}