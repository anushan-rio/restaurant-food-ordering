package com.restaurant.restaurant_api.service;

import com.restaurant.restaurant_api.dto.request.CreateWaiterRequestDto;
import com.restaurant.restaurant_api.dto.response.RegisterResponseDto;
import com.restaurant.restaurant_api.model.Role;
import com.restaurant.restaurant_api.model.User;
import com.restaurant.restaurant_api.repository.RoleRepository;
import com.restaurant.restaurant_api.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class WaiterService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private RegisterResponseDto toResponseDto(User user) {
        Set<String> roleNames = user.getRoles()
                .stream()
                .map(Role::getName)
                .collect(Collectors.toSet());

        return new RegisterResponseDto(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getPhone(),
                user.isActive(),
                roleNames,
                user.getRestaurantId(),
                user.getCreatedByUserId(),
                user.getCreatedAt()
        );
    }

    public RegisterResponseDto createWaiter(CreateWaiterRequestDto request, Long restaurantId, Long userId) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        Role waiterRole = roleRepository.findByName("WAITER")
                .orElseThrow(() -> new RuntimeException("WAITER role not found"));

        User waiter = new User();
        waiter.setFirstName(request.getFirstName());
        waiter.setLastName(request.getLastName());
        waiter.setEmail(request.getEmail());
        waiter.setPhone(request.getPhone());
        waiter.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        waiter.setRestaurantId(restaurantId);
        waiter.setCreatedByUserId(userId);

        Set<Role> roles = new HashSet<>();
        roles.add(waiterRole);
        waiter.setRoles(roles);

        User saved = userRepository.save(waiter);
        return toResponseDto(saved);
    }

    public List<RegisterResponseDto> getWaitersByRestaurantId(Long restaurantId) {
        List<User> waiters = userRepository.findWaitersByRestaurantId(restaurantId);
        return waiters.stream()
                .map(this::toResponseDto)
                .collect(Collectors.toList());
    }

    public RegisterResponseDto updateWaiter(Long id, CreateWaiterRequestDto request) {
        User waiter = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Waiter not found"));

        waiter.setFirstName(request.getFirstName());
        waiter.setLastName(request.getLastName());
        waiter.setPhone(request.getPhone());

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            waiter.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        }

        User updated = userRepository.save(waiter);
        return toResponseDto(updated);
    }

    public RegisterResponseDto setWaiterActiveStatus(Long id, boolean active) {
        User waiter = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Waiter not found"));

        waiter.setActive(active);
        User updated = userRepository.save(waiter);
        return toResponseDto(updated);
    }

    public void deleteWaiter(Long id) {
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("Waiter not found");
        }
        userRepository.deleteById(id);
    }
}