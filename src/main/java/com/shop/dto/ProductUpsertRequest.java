package com.shop.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Map;

@Data
public class ProductUpsertRequest {
    @NotBlank
    private String masp;

    @NotBlank
    private String name;

    @NotBlank
    private String company;

    private String img;

    /** Price string formatted like the existing frontend, e.g. "3.490.000" */
    @NotBlank
    private String price;

    private int star;
    private int rateCount;

    private Promo promo;

    private Map<String, String> detail;

    @Data
    public static class Promo {
        private String name;
        private String value;
    }
}
