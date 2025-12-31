package com.hutech.bookstore.controller;

import com.hutech.bookstore.dto.CategoryResponseDTO;
import com.hutech.bookstore.service.CategoryService;
import com.hutech.bookstore.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCategories(
            @RequestParam(required = false, defaultValue = "name") String sortBy,
            @RequestParam(required = false, defaultValue = "asc") String sortOrder) {
        
        Map<String, Object> data = categoryService.getCategories(sortBy, sortOrder);
        return ResponseEntity.ok(new ApiResponse<>(200, data, "Categories retrieved successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryResponseDTO>> getCategoryById(@PathVariable Long id) {
        CategoryResponseDTO categoryDTO = categoryService.getCategoryById(id);
        return ResponseEntity.ok(new ApiResponse<>(200, categoryDTO, "Category retrieved successfully"));
    }
}

