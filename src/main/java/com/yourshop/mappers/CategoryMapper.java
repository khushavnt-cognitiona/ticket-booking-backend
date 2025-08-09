package com.yourshop.mappers;

import com.yourshop.dto.category.CategoryRequest;
import com.yourshop.dto.category.CategoryResponse;
import com.yourshop.entities.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    CategoryResponse toResponse(Category category);

    @Mapping(target = "id", ignore = true)
    Category toEntity(CategoryRequest request);
}