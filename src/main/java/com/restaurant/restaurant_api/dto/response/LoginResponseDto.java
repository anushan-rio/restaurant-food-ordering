package com.restaurant.restaurant_api.dto.response;

import java.util.Set;

public class LoginResponseDto {

    private String token;
    private String tokenType = "Bearer";
    private Long userId;
    private String email;
    private Set<String> roles;
    private Long restaurantId;

    public LoginResponseDto() {
    }

    public LoginResponseDto(String token, Long userId, String email, Set<String> roles, Long restaurantId) {
        this.token = token;
        this.userId = userId;
        this.email = email;
        this.roles = roles;
        this.restaurantId = restaurantId;
    }

    // ---- Getters and Setters ----
    public Long getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Long restaurantId) { this.restaurantId = restaurantId; }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Set<String> getRoles() {
        return roles;
    }

    public void setRoles(Set<String> roles) {
        this.roles = roles;
    }
}