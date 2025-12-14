package com.shop.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "order_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order order;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Product product;

    @Column(nullable = false, length = 32)
    private String productMasp;

    @Column(nullable = false, length = 256)
    private String productName;

    @Column(nullable = false)
    private long unitPriceVnd;

    @Column(nullable = false, length = 32)
    private String unitPriceText;

    @Column(nullable = false)
    private int quantity;
}
