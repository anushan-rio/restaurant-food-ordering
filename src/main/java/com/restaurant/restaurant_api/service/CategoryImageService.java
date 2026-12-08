package com.restaurant.restaurant_api.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.restaurant.restaurant_api.model.Category;
import com.restaurant.restaurant_api.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@Service
public class CategoryImageService {

    @Autowired
    private Cloudinary cloudinary;

    @Autowired
    private CategoryRepository categoryRepository;

    public String uploadCategoryImage(Long categoryId, MultipartFile file) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        try {
            Map uploadResult = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "folder", "category_images",
                            "public_id", "category_" + categoryId,
                            "overwrite", true
                    )
            );

            String imageUrl = (String) uploadResult.get("secure_url");
            category.setImageUrl(imageUrl);
            categoryRepository.save(category);

            return imageUrl;
        } catch (Exception e) {
            throw new RuntimeException("Failed to upload category image: " + e.getMessage());
        }
    }
}