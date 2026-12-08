package com.restaurant.restaurant_api.controller;

import com.restaurant.restaurant_api.dto.request.CreateWaiterRequestDto;
import com.restaurant.restaurant_api.dto.response.RegisterResponseDto;
import com.restaurant.restaurant_api.payload.ApiResponseDto;
import com.restaurant.restaurant_api.service.WaiterService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/staff/waiters")
public class WaiterController {

    @Autowired
    private WaiterService waiterService;

    @PostMapping
    public ResponseEntity<ApiResponseDto<RegisterResponseDto>> createWaiter(
            @Valid @RequestBody CreateWaiterRequestDto request,
            @RequestParam Long restaurantId,
            @RequestParam Long userId) {
        try {
            RegisterResponseDto response = waiterService.createWaiter(request, restaurantId, userId);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponseDto.success("Waiter created successfully", response));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponseDto.failure(e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<ApiResponseDto<List<RegisterResponseDto>>> getWaitersByRestaurantId(
            @RequestParam Long restaurantId) {
        try {
            List<RegisterResponseDto> response = waiterService.getWaitersByRestaurantId(restaurantId);
            return ResponseEntity.ok(ApiResponseDto.success("Waiters fetched successfully", response));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponseDto.failure(e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponseDto<RegisterResponseDto>> updateWaiter(
            @PathVariable Long id,
            @Valid @RequestBody CreateWaiterRequestDto request) {
        try {
            RegisterResponseDto response = waiterService.updateWaiter(id, request);
            return ResponseEntity.ok(ApiResponseDto.success("Waiter updated successfully", response));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponseDto.failure(e.getMessage()));
        }
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponseDto<RegisterResponseDto>> setWaiterActiveStatus(
            @PathVariable Long id,
            @RequestParam boolean active) {
        try {
            RegisterResponseDto response = waiterService.setWaiterActiveStatus(id, active);
            return ResponseEntity.ok(ApiResponseDto.success("Waiter status updated successfully", response));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponseDto.failure(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponseDto<Void>> deleteWaiter(@PathVariable Long id) {
        try {
            waiterService.deleteWaiter(id);
            return ResponseEntity.ok(ApiResponseDto.success("Waiter deleted successfully", null));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponseDto.failure(e.getMessage()));
        }
    }
}