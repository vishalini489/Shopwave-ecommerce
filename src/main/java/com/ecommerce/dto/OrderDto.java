package com.ecommerce.dto;

import com.ecommerce.entity.Order;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class OrderDto {

    @Data
    public static class CheckoutRequest {
        private String firstName;
        private String lastName;
        private String address;
        private String city;
        private String state;
        private String zipCode;
        private String country;
        private String phone;
        private String paymentMethod;
        private String notes;
    }

    @Data
    public static class OrderItemResponse {
        private Long id;
        private Long productId;
        private String productName;
        private String productImage;
        private Integer quantity;
        private BigDecimal unitPrice;
        private BigDecimal subTotal;
    }

    @Data
    public static class OrderResponse {
        private Long id;
        private String orderNumber;
        private List<OrderItemResponse> orderItems;
        private String status;
        private BigDecimal totalAmount;
        private BigDecimal shippingAmount;
        private BigDecimal taxAmount;
        private String shippingFirstName;
        private String shippingLastName;
        private String shippingAddress;
        private String shippingCity;
        private String shippingState;
        private String shippingZipCode;
        private String shippingCountry;
        private String shippingPhone;
        private String paymentMethod;
        private String paymentStatus;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    @Data
    public static class StatusUpdateRequest {
        private Order.OrderStatus status;
    }

    @Data
    public static class DashboardStats {
        private long totalOrders;
        private long totalProducts;
        private long totalUsers;
        private BigDecimal totalRevenue;
        private long pendingOrders;
        private long processingOrders;
        private long deliveredOrders;
    }
}
