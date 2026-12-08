package com.restaurant.restaurant_api.service;

import com.restaurant.restaurant_api.dto.response.RestaurantTableResponseDto;
import com.restaurant.restaurant_api.model.RestaurantTable;
import com.restaurant.restaurant_api.model.User;
import com.restaurant.restaurant_api.repository.RestaurantTableRepository;
import com.restaurant.restaurant_api.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RestaurantTableService {

    @Autowired
    private RestaurantTableRepository restaurantTableRepository;

    @Autowired
    private UserRepository userRepository;

    public List<RestaurantTableResponseDto> getTablesForLoggedInUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRestaurantId() == null) {
            throw new RuntimeException("This account is not assigned to any restaurant");
        }

        List<RestaurantTable> tables = restaurantTableRepository.findByRestaurantId(user.getRestaurantId());

        return tables.stream()
                .map(t -> new RestaurantTableResponseDto(
                        t.getId(),
                        t.getRestaurantId(),
                        t.getTableNumber(),
                        t.getCapacity(),
                        t.getStatus()
                ))
                .collect(Collectors.toList());
    }
}