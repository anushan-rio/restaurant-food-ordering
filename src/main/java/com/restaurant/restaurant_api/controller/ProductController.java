package com.restaurant.restaurant_api.controller;

import com.restaurant.restaurant_api.dto.request.ProductRequestDto;
import com.restaurant.restaurant_api.dto.response.ProductResponseDto;
import com.restaurant.restaurant_api.payload.ApiResponseDto;
import com.restaurant.restaurant_api.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class ProductController {

    @Autowired
    private ProductService productService;

    @PostMapping("/products/{userId}")
    public ResponseEntity<ApiResponseDto<ProductResponseDto>> createProduct(
            @PathVariable Long userId,
            @Valid @RequestBody ProductRequestDto request) {
        try {
            ProductResponseDto response = productService.createProduct(request, userId);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponseDto.success("Product created successfully", response));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponseDto.failure(e.getMessage()));
        }
    }

    @GetMapping("/products")
    public ResponseEntity<ApiResponseDto<List<ProductResponseDto>>> getProductsByRestaurantId(
            @RequestParam Long restaurantId) {
        try {
            List<ProductResponseDto> response = productService.getProductsByRestaurantId(restaurantId);
            return ResponseEntity.ok(ApiResponseDto.success("Products fetched successfully", response));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponseDto.failure(e.getMessage()));
        }
    }

    @PutMapping("/products/{id}")
    public ResponseEntity<ApiResponseDto<ProductResponseDto>> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequestDto request) {
        try {
            ProductResponseDto response = productService.updateProduct(id, request);
            return ResponseEntity.ok(ApiResponseDto.success("Product updated successfully", response));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponseDto.failure(e.getMessage()));
        }
    }

    @DeleteMapping("/products/{id}")
    public ResponseEntity<ApiResponseDto<Void>> deleteProduct(@PathVariable Long id) {
        try {
            productService.deleteProduct(id);
            return ResponseEntity.ok(ApiResponseDto.success("Product deleted successfully", null));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponseDto.failure(e.getMessage()));
        }
    }
}