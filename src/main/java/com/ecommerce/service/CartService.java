package com.ecommerce.service;

import com.ecommerce.dto.CartDto;

public interface CartService {
    CartDto.CartResponse getCart(Long userId);
    CartDto.CartResponse addToCart(Long userId, CartDto.AddItemRequest request);
    CartDto.CartResponse updateCartItem(Long userId, Long itemId, CartDto.UpdateItemRequest request);
    CartDto.CartResponse removeFromCart(Long userId, Long itemId);
    void clearCart(Long userId);
}
