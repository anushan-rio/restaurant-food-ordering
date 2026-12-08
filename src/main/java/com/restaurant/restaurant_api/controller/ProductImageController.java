package com.restaurant.restaurant_api.controller;

import com.restaurant.restaurant_api.payload.ApiResponseDto;
import com.restaurant.restaurant_api.service.ProductImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin/products")
public class ProductImageController {

    @Autowired
    private ProductImageService productImageService;

    @PostMapping(value = "/{productId}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponseDto<String>> uploadProductImage(
            @PathVariable Long productId,
            @RequestParam("file") MultipartFile file) {
        try {
            String imageUrl = productImageService.uploadProductImage(productId, file);
            return ResponseEntity.ok(ApiResponseDto.success("Product image uploaded successfully", imageUrl));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponseDto.failure(e.getMessage()));
        }
    }

    @PutMapping(value = "/{productId}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponseDto<String>> updateProductImage(
            @PathVariable Long productId,
            @RequestParam("file") MultipartFile file) {
        try {
            String imageUrl = productImageService.uploadProductImage(productId, file);
            return ResponseEntity.ok(ApiResponseDto.success("Product image updated successfully", imageUrl));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponseDto.failure(e.getMessage()));
        }
    }
}