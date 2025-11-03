package com.demoproject.expenseservice.mapper;

import com.demoproject.expenseservice.dto.ExpenseRequest;
import com.demoproject.expenseservice.dto.ExpenseResponse;
import com.demoproject.expenseservice.entity.Expense;
import org.mapstruct.*;


@Mapper(componentModel = "spring")
public interface ExpenseMapper {

//    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true) // handled in service
    Expense toEntity(ExpenseRequest request);

    @Mapping(target = "category", source = "category.name")
    ExpenseResponse toResponse(Expense expense);

    @Mapping(target = "category", ignore = true)
    void updateEntityFromRequest(ExpenseRequest request, @MappingTarget Expense expense);

}

