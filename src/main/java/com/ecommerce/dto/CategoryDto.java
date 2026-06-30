package com.ecommerce.dto;

import lombok.Data;

import java.time.LocalDateTime;

public class CategoryDto {

    @Data
    public static class Request {
        private String name;
        private String description;
        private String imageUrl;
        private String slug;
    }

    @Data
    public static class Response {
        private Long id;
        private String name;
        private String description;
        private String imageUrl;
        private String slug;
        private boolean active;
        private LocalDateTime createdAt;
        private int productCount;
    }
}
