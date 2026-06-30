package com.ecommerce.service;

import com.ecommerce.dto.OrderDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface OrderService {
    OrderDto.OrderResponse placeOrder(Long userId, OrderDto.CheckoutRequest request);
    List<OrderDto.OrderResponse> getUserOrders(Long userId);
    OrderDto.OrderResponse getOrderById(Long orderId, Long userId);
    Page<OrderDto.OrderResponse> getAllOrders(Pageable pageable);
    OrderDto.OrderResponse updateOrderStatus(Long orderId, OrderDto.StatusUpdateRequest request);
    OrderDto.DashboardStats getDashboardStats();
}
