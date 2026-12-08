package com.restaurant.restaurant_api.controller;

import com.restaurant.restaurant_api.payload.ApiResponseDto;
import com.restaurant.restaurant_api.service.CategoryImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin/categories")
public class CategoryImageController {

    @Autowired
    private CategoryImageService categoryImageService;

    @PostMapping(value = "/{categoryId}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponseDto<String>> uploadCategoryImage(
            @PathVariable Long categoryId,
            @RequestParam("file") MultipartFile file) {
        try {
            String imageUrl = categoryImageService.uploadCategoryImage(categoryId, file);
            return ResponseEntity.ok(ApiResponseDto.success("Category image uploaded successfully", imageUrl));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponseDto.failure(e.getMessage()));
        }
    }

    @PutMapping(value = "/{categoryId}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponseDto<String>> updateCategoryImage(
            @PathVariable Long categoryId,
            @RequestParam("file") MultipartFile file) {
        try {
            String imageUrl = categoryImageService.uploadCategoryImage(categoryId, file);
            return ResponseEntity.ok(ApiResponseDto.success("Category image updated successfully", imageUrl));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponseDto.failure(e.getMessage()));
        }
    }
}