package com.shop.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "products", indexes = {
        @Index(name = "idx_products_masp", columnList = "masp", unique = true),
        @Index(name = "idx_products_company", columnList = "company")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Product code used by the existing frontend (e.g., "Sam0").
     */
    @Column(nullable = false, unique = true, length = 32)
    private String masp;

    @Column(nullable = false, length = 256)
    private String name;

    @Column(nullable = false, length = 64)
    private String company;

    @Column(length = 1024)
    private String img;

    /**
     * Canonical numeric price in VND.
     */
    @Column(nullable = false)
    private long priceVnd;

    /**
     * Display price string used by the frontend (e.g., "3.490.000").
     */
    @Column(nullable = false, length = 32)
    private String priceText;

    private int star;

    private int rateCount;

    @Column(length = 32)
    private String promoName;

    @Column(length = 64)
    private String promoValueText;

    @Lob
    @Column(columnDefinition = "CLOB")
    private String detailJson;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        if (createdAt == null) createdAt = now;
        if (updatedAt == null) updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }
}
