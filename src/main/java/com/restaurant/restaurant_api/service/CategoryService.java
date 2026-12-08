package com.restaurant.restaurant_api.service;

import com.restaurant.restaurant_api.dto.request.CategoryRequestDto;
import com.restaurant.restaurant_api.dto.response.CategoryResponseDto;
import com.restaurant.restaurant_api.model.Category;
import com.restaurant.restaurant_api.model.Restaurants;
import com.restaurant.restaurant_api.repository.CategoryRepository;
import com.restaurant.restaurant_api.repository.RestaurantsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private RestaurantsRepository restaurantsRepository;

    public CategoryResponseDto createCategory(CategoryRequestDto request, Long userId) {
        Category category = new Category();
        category.setName(request.getName());
        category.setDescription(request.getDescription());
        category.setImageUrl(request.getImageUrl());
        category.setRestaurantId(request.getRestaurantId());
        category.setUserId(userId);

        Category saved = categoryRepository.save(category);

        String restaurantName = restaurantsRepository.findById(saved.getRestaurantId())
                .map(Restaurants::getName)
                .orElse(null);

        return new CategoryResponseDto(
                saved.getId(),
                saved.getName(),
                saved.getDescription(),
                saved.getImageUrl(),
                saved.getRestaurantId(),
                restaurantName,
                saved.getUserId(),
                saved.isActive(),
                saved.getCreatedAt(),
                saved.getUpdatedAt()
        );
    }

    public List<CategoryResponseDto> getCategoriesByRestaurantId(Long restaurantId) {
        List<Category> categories = categoryRepository.findByRestaurantId(restaurantId);

        String restaurantName = restaurantsRepository.findById(restaurantId)
                .map(Restaurants::getName)
                .orElse(null);

        return categories.stream()
                .map(category -> new CategoryResponseDto(
                        category.getId(),
                        category.getName(),
                        category.getDescription(),
                        category.getImageUrl(),
                        category.getRestaurantId(),
                        restaurantName,
                        category.getUserId(),
                        category.isActive(),
                        category.getCreatedAt(),
                        category.getUpdatedAt()
                ))
                .collect(Collectors.toList());
    }

    public CategoryResponseDto updateCategory(Long id, CategoryRequestDto request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        category.setName(request.getName());
        category.setDescription(request.getDescription());
        if (request.getImageUrl() != null) {
            category.setImageUrl(request.getImageUrl());
        }
        category.setRestaurantId(request.getRestaurantId());

        Category updated = categoryRepository.save(category);

        String restaurantName = restaurantsRepository.findById(updated.getRestaurantId())
                .map(Restaurants::getName)
                .orElse(null);

        return new CategoryResponseDto(
                updated.getId(),
                updated.getName(),
                updated.getDescription(),
                updated.getImageUrl(),
                updated.getRestaurantId(),
                restaurantName,
                updated.getUserId(),
                updated.isActive(),
                updated.getCreatedAt(),
                updated.getUpdatedAt()
        );
    }

    public void deleteCategory(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new RuntimeException("Category not found");
        }
        categoryRepository.deleteById(id);
    }
}