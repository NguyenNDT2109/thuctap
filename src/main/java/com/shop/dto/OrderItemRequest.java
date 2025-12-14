package com.shop.dto;

import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class OrderItemRequest {
    /** Either productId OR masp must be provided. */
    private Long productId;

    /** Either productId OR masp must be provided. */
    private String masp;

    @Min(1)
    private int quantity;
}
