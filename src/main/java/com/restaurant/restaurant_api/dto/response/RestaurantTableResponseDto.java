package com.restaurant.restaurant_api.dto.response;

public class RestaurantTableResponseDto {

    private Long id;
    private Long restaurantId;
    private Integer tableNumber;
    private Integer capacity;
    private String status;

    public RestaurantTableResponseDto(Long id, Long restaurantId, Integer tableNumber,
                                       Integer capacity, String status) {
        this.id = id;
        this.restaurantId = restaurantId;
        this.tableNumber = tableNumber;
        this.capacity = capacity;
        this.status = status;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Long restaurantId) { this.restaurantId = restaurantId; }

    public Integer getTableNumber() { return tableNumber; }
    public void setTableNumber(Integer tableNumber) { this.tableNumber = tableNumber; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}