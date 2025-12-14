package com.shop.service;

import com.shop.dto.OrderRequest;
import com.shop.dto.OrderResponse;
import com.shop.model.*;
import com.shop.repository.OrderRepository;
import com.shop.util.PriceUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductService productService;

    public OrderResponse create(User user, OrderRequest request) {
        Order order = new Order();
        order.setUser(user);
        order.setStatus(OrderStatus.PENDING);

        long totalVnd = 0L;

        for (var itemReq : request.getItems()) {
            Product product = productService.getEntityByIdOrMasp(itemReq.getProductId(), itemReq.getMasp());
            int qty = Math.max(1, itemReq.getQuantity());

            OrderItem oi = OrderItem.builder()
                    .order(order)
                    .product(product)
                    .productMasp(product.getMasp())
                    .productName(product.getName())
                    .unitPriceVnd(product.getPriceVnd())
                    .unitPriceText(product.getPriceText())
                    .quantity(qty)
                    .build();

            order.getItems().add(oi);
            totalVnd += (long) qty * product.getPriceVnd();
        }

        order.setTotalVnd(totalVnd);
        order.setTotalText(PriceUtil.formatVnd(totalVnd));

        Order saved = orderRepository.save(order);
        return toDto(saved);
    }

    public List<OrderResponse> listMine(User user) {
        return orderRepository.findByUserOrderByCreatedAtDesc(user)
                .stream()
                .map(this::toDto)
                .toList();
    }

    public List<OrderResponse> listAll() {
        return orderRepository.findAll()
                .stream()
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .map(this::toDto)
                .toList();
    }

    public OrderResponse updateStatus(long orderId, OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));
        order.setStatus(status);
        return toDto(orderRepository.save(order));
    }

    public OrderResponse toDto(Order order) {
        var items = order.getItems().stream()
                .map(oi -> {
                    long lineTotalVnd = (long) oi.getQuantity() * oi.getUnitPriceVnd();
                    return OrderResponse.OrderItemResponse.builder()
                            .productId(oi.getProduct().getId())
                            .masp(oi.getProductMasp())
                            .name(oi.getProductName())
                            .quantity(oi.getQuantity())
                            .unitPrice(oi.getUnitPriceText())
                            .lineTotal(PriceUtil.formatVnd(lineTotalVnd))
                            .build();
                })
                .toList();

        return OrderResponse.builder()
                .id(order.getId())
                .status(order.getStatus())
                .total(order.getTotalText())
                .createdAt(order.getCreatedAt())
                .items(items)
                .build();
    }
}
