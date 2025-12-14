package com.shop.dto;

import lombok.*;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductDto {
    private Long id;
    private String masp;
    private String name;
    private String company;
    private String img;

    /** Price string formatted like the existing frontend, e.g. "3.490.000" */
    private String price;

    private int star;
    private int rateCount;

    private PromoDto promo;

    private Map<String, String> detail;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PromoDto {
        private String name;
        private String value;
    }
}
