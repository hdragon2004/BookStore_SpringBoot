package com.hutech.bookstore.service;

import com.hutech.bookstore.dto.CategoryResponseDTO;
import com.hutech.bookstore.exception.AppException;
import com.hutech.bookstore.model.Category;
import com.hutech.bookstore.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categoryRepository;

    /**
     * Lấy danh sách categories với sorting
     */
    public Map<String, Object> getCategories(String sortBy, String sortOrder) {
        // Tạo Sort object
        Sort sort = sortOrder != null && sortOrder.equalsIgnoreCase("desc") 
            ? Sort.by(sortBy != null ? sortBy : "name").descending() 
            : Sort.by(sortBy != null ? sortBy : "name").ascending();
        
        // Lấy tất cả categories
        List<Category> categories = categoryRepository.findAll(sort);
        
        // Lọc các category chưa bị xóa
        List<Category> activeCategories = categories.stream()
            .filter(cat -> !cat.getIsDeleted())
            .collect(Collectors.toList());
        
        // Convert to DTOs
        List<CategoryResponseDTO> categoryDTOs = activeCategories.stream()
            .map(CategoryResponseDTO::fromEntity)
            .collect(Collectors.toList());
        
        // Build response data
        Map<String, Object> data = new HashMap<>();
        data.put("categories", categoryDTOs);
        data.put("total", categoryDTOs.size());
        
        return data;
    }

    /**
     * Lấy category theo ID
     */
    public CategoryResponseDTO getCategoryById(Long id) {
        Optional<Category> categoryOpt = categoryRepository.findById(id);
        if (categoryOpt.isEmpty() || categoryOpt.get().getIsDeleted()) {
            throw new AppException("Category not found", 404);
        }
        return CategoryResponseDTO.fromEntity(categoryOpt.get());
    }
}

