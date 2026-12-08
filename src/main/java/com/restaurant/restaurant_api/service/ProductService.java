package com.restaurant.restaurant_api.service;

import com.restaurant.restaurant_api.dto.request.ProductRequestDto;
import com.restaurant.restaurant_api.dto.response.ProductResponseDto;
import com.restaurant.restaurant_api.model.Category;
import com.restaurant.restaurant_api.model.Product;
import com.restaurant.restaurant_api.model.Restaurants;
import com.restaurant.restaurant_api.repository.CategoryRepository;
import com.restaurant.restaurant_api.repository.ProductRepository;
import com.restaurant.restaurant_api.repository.RestaurantsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private RestaurantsRepository restaurantsRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    private ProductResponseDto toResponseDto(Product product) {
        String restaurantName = restaurantsRepository.findById(product.getRestaurantId())
                .map(Restaurants::getName)
                .orElse(null);

        String categoryName = categoryRepository.findById(product.getCategoryId())
                .map(Category::getName)
                .orElse(null);

        return new ProductResponseDto(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getCategoryId(),
                categoryName,
                product.getPrice(),
                product.getImageUrl(),
                product.isAvailable(),
                product.isActive(),
                product.getRestaurantId(),
                restaurantName,
                product.getUserId(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }

    public ProductResponseDto createProduct(ProductRequestDto request, Long userId) {
        Product product = new Product();
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setCategoryId(request.getCategoryId());
        product.setPrice(request.getPrice());
        product.setImageUrl(request.getImageUrl());
        product.setAvailable(request.isAvailable());
        product.setRestaurantId(request.getRestaurantId());
        product.setUserId(userId);

        Product saved = productRepository.save(product);
        return toResponseDto(saved);
    }

    public List<ProductResponseDto> getProductsByRestaurantId(Long restaurantId) {
        List<Product> products = productRepository.findByRestaurantId(restaurantId);
        return products.stream()
                .map(this::toResponseDto)
                .collect(Collectors.toList());
    }

    public ProductResponseDto updateProduct(Long id, ProductRequestDto request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setCategoryId(request.getCategoryId());
        product.setPrice(request.getPrice());
        if (request.getImageUrl() != null) {
            product.setImageUrl(request.getImageUrl());
        }
        product.setAvailable(request.isAvailable());
        product.setRestaurantId(request.getRestaurantId());

        Product updated = productRepository.save(product);
        return toResponseDto(updated);
    }

    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new RuntimeException("Product not found");
        }
        productRepository.deleteById(id);
    }
}