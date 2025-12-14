package com.shop.controller;

import com.shop.dto.OrderResponse;
import com.shop.dto.UserResponse;
import com.shop.model.OrderStatus;
import com.shop.model.User;
import com.shop.repository.UserRepository;
import com.shop.service.OrderService;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final OrderService orderService;
    private final UserRepository userRepository;

    @GetMapping("/orders")
    public List<OrderResponse> allOrders() {
        return orderService.listAll();
    }

    @PutMapping("/orders/{id}/status")
    public OrderResponse updateOrderStatus(@PathVariable long id, @RequestBody StatusUpdateRequest req) {
        if (req == null || req.getStatus() == null) {
            throw new IllegalArgumentException("status is required");
        }
        return orderService.updateStatus(id, req.getStatus());
    }

    @GetMapping("/users")
    public List<UserResponse> allUsers() {
        return userRepository.findAll().stream()
                .map(AdminController::toUserResponse)
                .toList();
    }

    @PutMapping("/users/{id}/lock")
    public UserResponse setUserLock(@PathVariable long id, @RequestParam boolean off) {
        User u = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        u.setOff(off);
        return toUserResponse(userRepository.save(u));
    }

    @Data
    public static class StatusUpdateRequest {
        @NotNull
        private OrderStatus status;
    }

    private static UserResponse toUserResponse(User u) {
        return UserResponse.builder()
                .id(u.getId())
                .username(u.getUsername())
                .firstName(u.getFirstName())
                .lastName(u.getLastName())
                .email(u.getEmail())
                .off(u.isOff())
                .role(u.getRole())
                .build();
    }
}
