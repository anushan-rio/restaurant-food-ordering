package com.restaurant.restaurant_api.repository;

import com.restaurant.restaurant_api.model.Category;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
	List<Category> findByRestaurantId(Long restaurantId);
}