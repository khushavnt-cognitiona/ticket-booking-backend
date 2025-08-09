package com.yourshop.mappers;

import com.yourshop.dto.product.ProductRequest;
import com.yourshop.dto.product.ProductResponse;
import com.yourshop.entities.Category;
import com.yourshop.entities.Product;
import com.yourshop.entities.Vendor;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    @Mapping(source = "category.id", target = "categoryId")
    @Mapping(source = "vendor.id", target = "vendorId")
    ProductResponse toResponse(Product product);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", expression = "java(toCategory(productRequest.getCategoryId()))")
    @Mapping(target = "vendor", expression = "java(toVendor(productRequest.getVendorId()))")
    Product toEntity(ProductRequest productRequest);

    @AfterMapping
    default void setRelations(@MappingTarget Product product, ProductRequest req) {
        if (req.getCategoryId() != null) product.setCategory(toCategory(req.getCategoryId()));
        if (req.getVendorId() != null) product.setVendor(toVendor(req.getVendorId()));
    }

    default Category toCategory(Long id) {
        if (id == null) return null;
        Category c = new Category();
        c.setId(id);
        return c;
    }

    default Vendor toVendor(Long id) {
        if (id == null) return null;
        Vendor v = new Vendor();
        v.setId(id);
        return v;
    }
}