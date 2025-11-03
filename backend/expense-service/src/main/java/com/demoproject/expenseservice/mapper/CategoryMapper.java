package com.demoproject.expenseservice.mapper;

import com.demoproject.expenseservice.dto.CategoryRequest;
import com.demoproject.expenseservice.dto.CategoryResponse;
import com.demoproject.expenseservice.entity.Category;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    // Convert entity → response DTO
    CategoryResponse toResponse(Category category);

    // Convert request → entity (userId set separately in service)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userId", ignore = true) // handled in service layer
    Category toEntity(CategoryRequest request);

    // Update existing entity from request
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "id", ignore = true)
    void updateEntityFromRequest(CategoryRequest request, @MappingTarget Category category);
}
