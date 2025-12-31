package com.hutech.bookstore.service;

import com.hutech.bookstore.dto.BookResponseDTO;
import com.hutech.bookstore.exception.AppException;
import com.hutech.bookstore.model.Book;
import com.hutech.bookstore.model.Category;
import com.hutech.bookstore.repository.BookRepository;
import com.hutech.bookstore.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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
public class BookService {

    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;

    /**
     * Lấy danh sách sách với các filter và pagination
     */
    public Map<String, Object> getBooks(
            Integer page,
            Integer limit,
            String search,
            Long categoryId,
            Double minPrice,
            Double maxPrice,
            String stock,
            String sortBy,
            String sortOrder) {
        
        // Tạo Sort object
        Sort sort = sortOrder != null && sortOrder.equalsIgnoreCase("asc") 
            ? Sort.by(sortBy != null ? sortBy : "createdAt").ascending() 
            : Sort.by(sortBy != null ? sortBy : "createdAt").descending();
        
        // Tạo Pageable
        Pageable pageable;
        if (page != null && limit != null && page > 0 && limit > 0) {
            pageable = PageRequest.of(page - 1, limit, sort);
        } else {
            pageable = Pageable.unpaged();
        }
        
        // Query books dựa trên filters
        Page<Book> booksPage = queryBooks(search, categoryId, minPrice, maxPrice, pageable);
        
        // Filter by stock nếu có
        List<Book> filteredBooks = booksPage.getContent();
        if ("inStock".equalsIgnoreCase(stock)) {
            filteredBooks = filteredBooks.stream()
                .filter(book -> book.getStock() != null && book.getStock() > 0)
                .collect(Collectors.toList());
        }
        
        // Convert to DTOs
        List<BookResponseDTO> bookDTOs = filteredBooks.stream()
            .map(BookResponseDTO::fromEntity)
            .collect(Collectors.toList());
        
        // Build response data
        Map<String, Object> data = new HashMap<>();
        if (page != null && limit != null) {
            data.put("books", bookDTOs);
            long totalItems = "inStock".equalsIgnoreCase(stock) 
                ? bookDTOs.size() 
                : booksPage.getTotalElements();
            Map<String, Object> paginationMap = new HashMap<>();
            paginationMap.put("currentPage", booksPage.getNumber() + 1);
            paginationMap.put("totalPages", booksPage.getTotalPages());
            paginationMap.put("totalItems", totalItems);
            paginationMap.put("totalBooks", totalItems);
            paginationMap.put("pageSize", booksPage.getSize());
            paginationMap.put("limit", booksPage.getSize());
            data.put("pagination", paginationMap);
        } else {
            data.put("books", bookDTOs);
            data.put("total", bookDTOs.size());
        }
        
        return data;
    }

    /**
     * Lấy sách theo ID
     */
    public BookResponseDTO getBookById(Long id) {
        Optional<Book> bookOpt = bookRepository.findByIdAndIsDeletedFalse(id);
        if (bookOpt.isEmpty()) {
            throw new AppException("Book not found", 404);
        }
        return BookResponseDTO.fromEntity(bookOpt.get());
    }

    /**
     * Query books dựa trên các filters
     */
    private Page<Book> queryBooks(
            String search,
            Long categoryId,
            Double minPrice,
            Double maxPrice,
            Pageable pageable) {
        
        if (search != null && !search.trim().isEmpty()) {
            return bookRepository.searchBooks(search.trim(), pageable);
        } else if (minPrice != null && maxPrice != null) {
            return bookRepository.findByPriceRange(minPrice, maxPrice, pageable);
        } else if (categoryId != null) {
            Optional<Category> categoryOpt = categoryRepository.findById(categoryId);
            if (categoryOpt.isPresent() && !categoryOpt.get().getIsDeleted()) {
                return bookRepository.findByCategoryAndIsDeletedFalseAndIsActiveTrue(
                    categoryOpt.get(), 
                    pageable
                );
            } else {
                return Page.empty(pageable);
            }
        } else {
            return bookRepository.findByIsDeletedFalseAndIsActiveTrue(pageable);
        }
    }
}

