package com.shop.controller;

import com.shop.dto.OrderRequest;
import com.shop.dto.OrderResponse;
import com.shop.model.User;
import com.shop.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public OrderResponse create(@AuthenticationPrincipal User user,
                                @Valid @RequestBody OrderRequest request) {
        return orderService.create(user, request);
    }

    @GetMapping("/me")
    public List<OrderResponse> myOrders(@AuthenticationPrincipal User user) {
        return orderService.listMine(user);
    }
}
