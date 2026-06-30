package com.ecommerce.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

public class CartDto {

    @Data
    public static class AddItemRequest {
        private Long productId;
        private Integer quantity = 1;
    }

    @Data
    public static class UpdateItemRequest {
        private Integer quantity;
    }

    @Data
    public static class CartItemResponse {
        private Long id;
        private Long productId;
        private String productName;
        private String productImage;
        private BigDecimal unitPrice;
        private Integer quantity;
        private BigDecimal subTotal;
    }

    @Data
    public static class CartResponse {
        private Long id;
        private List<CartItemResponse> items;
        private BigDecimal totalAmount;
        private int totalItems;
    }
}
