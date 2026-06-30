package com.ecommerce.service.impl;

import com.ecommerce.dto.OrderDto;
import com.ecommerce.entity.*;
import com.ecommerce.exception.BadRequestException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.*;
import com.ecommerce.service.CartService;
import com.ecommerce.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final CartService cartService;

    @Override
    public OrderDto.OrderResponse placeOrder(Long userId, OrderDto.CheckoutRequest req) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new BadRequestException("Cart is empty"));
        if (cart.getItems().isEmpty())
            throw new BadRequestException("Cannot place order with empty cart");

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Order order = Order.builder()
                .orderNumber("SW-" + System.currentTimeMillis())
                .user(user)
                .shippingFirstName(req.getFirstName())
                .shippingLastName(req.getLastName())
                .shippingAddress(req.getAddress())
                .shippingCity(req.getCity())
                .shippingState(req.getState())
                .shippingZipCode(req.getZipCode())
                .shippingCountry(req.getCountry())
                .shippingPhone(req.getPhone())
                .notes(req.getNotes())
                .paymentMethod(req.getPaymentMethod() != null
                        ? Order.PaymentMethod.valueOf(req.getPaymentMethod().toUpperCase().replace(" ", "_"))
                        : Order.PaymentMethod.CREDIT_CARD)
                .build();

        BigDecimal subtotal = BigDecimal.ZERO;
        for (CartItem cartItem : cart.getItems()) {
            Product product = cartItem.getProduct();
            if (product.getStock() < cartItem.getQuantity())
                throw new BadRequestException("Insufficient stock for: " + product.getName());

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .product(product)
                    .productName(product.getName())
                    .productImage(product.getImageUrl())
                    .quantity(cartItem.getQuantity())
                    .unitPrice(product.getPrice())
                    .build();
            order.getOrderItems().add(orderItem);

            product.setStock(product.getStock() - cartItem.getQuantity());
            productRepository.save(product);
            subtotal = subtotal.add(cartItem.getSubTotal());
        }

        BigDecimal shipping = subtotal.compareTo(BigDecimal.valueOf(100)) >= 0
                ? BigDecimal.ZERO : BigDecimal.valueOf(5.99);
        BigDecimal tax = subtotal.multiply(BigDecimal.valueOf(0.08));
        order.setShippingAmount(shipping);
        order.setTaxAmount(tax.setScale(2, java.math.RoundingMode.HALF_UP));
        order.setTotalAmount(subtotal.add(shipping).add(tax).setScale(2, java.math.RoundingMode.HALF_UP));
        order.setStatus(Order.OrderStatus.CONFIRMED);
        order.setPaymentStatus(Order.PaymentStatus.COMPLETED);
        order.setPaymentTransactionId("TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());

        Order saved = orderRepository.save(order);
        cartService.clearCart(userId);
        return toResponse(saved);
    }

    @Override
    public List<OrderDto.OrderResponse> getUserOrders(Long userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream().map(this::toResponse).toList();
    }

    @Override
    public OrderDto.OrderResponse getOrderById(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        if (!order.getUser().getId().equals(userId))
            throw new BadRequestException("Access denied");
        return toResponse(order);
    }

    @Override
    public Page<OrderDto.OrderResponse> getAllOrders(Pageable pageable) {
        return orderRepository.findAllByOrderByCreatedAtDesc(pageable).map(this::toResponse);
    }

    @Override
    public OrderDto.OrderResponse updateOrderStatus(Long orderId, OrderDto.StatusUpdateRequest request) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
        order.setStatus(request.getStatus());
        return toResponse(orderRepository.save(order));
    }

    @Override
    public OrderDto.DashboardStats getDashboardStats() {
        OrderDto.DashboardStats stats = new OrderDto.DashboardStats();
        stats.setTotalOrders(orderRepository.count());
        stats.setTotalProducts(productRepository.countByActiveTrue());
        stats.setTotalUsers(userRepository.count());
        BigDecimal revenue = orderRepository.getTotalRevenue();
        stats.setTotalRevenue(revenue != null ? revenue : BigDecimal.ZERO);
        stats.setPendingOrders(orderRepository.countByStatus(Order.OrderStatus.PENDING));
        stats.setProcessingOrders(orderRepository.countByStatus(Order.OrderStatus.PROCESSING));
        stats.setDeliveredOrders(orderRepository.countByStatus(Order.OrderStatus.DELIVERED));
        return stats;
    }

    private OrderDto.OrderResponse toResponse(Order o) {
        OrderDto.OrderResponse r = new OrderDto.OrderResponse();
        r.setId(o.getId()); r.setOrderNumber(o.getOrderNumber());
        r.setStatus(o.getStatus().name()); r.setTotalAmount(o.getTotalAmount());
        r.setShippingAmount(o.getShippingAmount()); r.setTaxAmount(o.getTaxAmount());
        r.setShippingFirstName(o.getShippingFirstName()); r.setShippingLastName(o.getShippingLastName());
        r.setShippingAddress(o.getShippingAddress()); r.setShippingCity(o.getShippingCity());
        r.setShippingState(o.getShippingState()); r.setShippingZipCode(o.getShippingZipCode());
        r.setShippingCountry(o.getShippingCountry()); r.setShippingPhone(o.getShippingPhone());
        r.setPaymentMethod(o.getPaymentMethod().name()); r.setPaymentStatus(o.getPaymentStatus().name());
        r.setCreatedAt(o.getCreatedAt()); r.setUpdatedAt(o.getUpdatedAt());
        List<OrderDto.OrderItemResponse> items = o.getOrderItems().stream().map(i -> {
            OrderDto.OrderItemResponse ir = new OrderDto.OrderItemResponse();
            ir.setId(i.getId()); ir.setProductId(i.getProduct().getId());
            ir.setProductName(i.getProductName()); ir.setProductImage(i.getProductImage());
            ir.setQuantity(i.getQuantity()); ir.setUnitPrice(i.getUnitPrice());
            ir.setSubTotal(i.getSubTotal()); return ir;
        }).toList();
        r.setOrderItems(items);
        return r;
    }
}
