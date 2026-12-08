package com.restaurant.restaurant_api.controller;

import com.restaurant.restaurant_api.dto.response.RestaurantTableResponseDto;
import com.restaurant.restaurant_api.payload.ApiResponseDto;
import com.restaurant.restaurant_api.service.RestaurantTableService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/staff/tables")
public class RestaurantTableController {

    @Autowired
    private RestaurantTableService restaurantTableService;

    @GetMapping("/my")
    public ResponseEntity<ApiResponseDto<List<RestaurantTableResponseDto>>> getTablesForLoggedInUser() {
        try {
            List<RestaurantTableResponseDto> response = restaurantTableService.getTablesForLoggedInUser();
            return ResponseEntity.ok(ApiResponseDto.success("Tables fetched successfully", response));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponseDto.failure(e.getMessage()));
        }
    }
}