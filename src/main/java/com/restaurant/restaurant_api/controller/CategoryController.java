package com.restaurant.restaurant_api.controller;

import com.restaurant.restaurant_api.dto.request.CategoryRequestDto;
import com.restaurant.restaurant_api.dto.response.CategoryResponseDto;
import com.restaurant.restaurant_api.payload.ApiResponseDto;
import com.restaurant.restaurant_api.service.CategoryService;
import jakarta.validation.Valid;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @PostMapping("/categories/{userId}")
    public ResponseEntity<ApiResponseDto<CategoryResponseDto>> createCategory(
            @PathVariable Long userId,
            @Valid @RequestBody CategoryRequestDto request) {
        try {
            CategoryResponseDto response = categoryService.createCategory(request, userId);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponseDto.success("Category created successfully", response));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponseDto.failure(e.getMessage()));
        }
    }
    
    
    @GetMapping("/categories")
    public ResponseEntity<ApiResponseDto<List<CategoryResponseDto>>> getCategoriesByRestaurantId(
            @RequestParam Long restaurantId) {
        try {
            List<CategoryResponseDto> response = categoryService.getCategoriesByRestaurantId(restaurantId);
            return ResponseEntity.ok(ApiResponseDto.success("Categories fetched successfully", response));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponseDto.failure(e.getMessage()));
        }
    }
    
    @PutMapping("/categories/{id}")
    public ResponseEntity<ApiResponseDto<CategoryResponseDto>> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody CategoryRequestDto request) {
        try {
            CategoryResponseDto response = categoryService.updateCategory(id, request);
            return ResponseEntity.ok(ApiResponseDto.success("Category updated successfully", response));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponseDto.failure(e.getMessage()));
        }
    }

    @DeleteMapping("/categories/{id}")
    public ResponseEntity<ApiResponseDto<Void>> deleteCategory(@PathVariable Long id) {
        try {
            categoryService.deleteCategory(id);
            return ResponseEntity.ok(ApiResponseDto.success("Category deleted successfully", null));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponseDto.failure(e.getMessage()));
        }
    }
}