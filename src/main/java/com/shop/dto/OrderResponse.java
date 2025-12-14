package com.shop.dto;

import com.shop.model.OrderStatus;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.List;

@Data
@Builder
public class OrderResponse {
    private Long id;
    private OrderStatus status;
    private String total;
    private Instant createdAt;
    private List<OrderItemResponse> items;

    @Data
    @Builder
    public static class OrderItemResponse {
        private Long productId;
        private String masp;
        private String name;
        private int quantity;
        private String unitPrice;
        private String lineTotal;
    }
}
