package com.ecommerce.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class ProductDto {

    @Data
    public static class Request {
        @NotBlank(message = "Product name is required")
        private String name;

        private String description;

        @NotNull(message = "Price is required")
        @Positive(message = "Price must be positive")
        private BigDecimal price;

        private BigDecimal originalPrice;

        @PositiveOrZero(message = "Stock must be non-negative")
        private Integer stock = 0;

        private String imageUrl;
        private List<String> imageUrls;
        private String brand;
        private String sku;

        @NotNull(message = "Category ID is required")
        private Long categoryId;

        private boolean featured = false;
    }

    @Data
    public static class Response {
        private Long id;
        private String name;
        private String description;
        private BigDecimal price;
        private BigDecimal originalPrice;
        private Integer stock;
        private String imageUrl;
        private List<String> imageUrls;
        private String brand;
        private String sku;
        private Double rating;
        private Integer reviewCount;
        private CategoryDto.Response category;
        private boolean active;
        private boolean featured;
        private LocalDateTime createdAt;

        public Integer getDiscountPercent() {
            if (originalPrice != null && originalPrice.compareTo(BigDecimal.ZERO) > 0
                    && price.compareTo(originalPrice) < 0) {
                return originalPrice.subtract(price)
                        .multiply(BigDecimal.valueOf(100))
                        .divide(originalPrice, 0, java.math.RoundingMode.HALF_UP)
                        .intValue();
            }
            return 0;
        }
    }
}
