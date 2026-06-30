package com.ecommerce.service.impl;

import com.ecommerce.dto.CartDto;
import com.ecommerce.entity.Cart;
import com.ecommerce.entity.CartItem;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.User;
import com.ecommerce.exception.BadRequestException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.CartRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Override
    public CartDto.CartResponse getCart(Long userId) {
        Cart cart = getOrCreateCart(userId);
        return toResponse(cart);
    }

    @Override
    public CartDto.CartResponse addToCart(Long userId, CartDto.AddItemRequest request) {
        Cart cart = getOrCreateCart(userId);
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        if (product.getStock() < request.getQuantity())
            throw new BadRequestException("Insufficient stock. Available: " + product.getStock());

        Optional<CartItem> existingItem = cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(product.getId()))
                .findFirst();

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            int newQty = item.getQuantity() + request.getQuantity();
            if (product.getStock() < newQty)
                throw new BadRequestException("Insufficient stock. Available: " + product.getStock());
            item.setQuantity(newQty);
        } else {
            CartItem newItem = CartItem.builder()
                    .cart(cart).product(product).quantity(request.getQuantity()).build();
            cart.getItems().add(newItem);
        }
        return toResponse(cartRepository.save(cart));
    }

    @Override
    public CartDto.CartResponse updateCartItem(Long userId, Long itemId, CartDto.UpdateItemRequest request) {
        Cart cart = getOrCreateCart(userId);
        CartItem item = cart.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));

        if (request.getQuantity() <= 0) {
            cart.getItems().remove(item);
        } else {
            if (item.getProduct().getStock() < request.getQuantity())
                throw new BadRequestException("Insufficient stock");
            item.setQuantity(request.getQuantity());
        }
        return toResponse(cartRepository.save(cart));
    }

    @Override
    public CartDto.CartResponse removeFromCart(Long userId, Long itemId) {
        Cart cart = getOrCreateCart(userId);
        cart.getItems().removeIf(i -> i.getId().equals(itemId));
        return toResponse(cartRepository.save(cart));
    }

    @Override
    public void clearCart(Long userId) {
        Cart cart = getOrCreateCart(userId);
        cart.getItems().clear();
        cartRepository.save(cart);
    }

    private Cart getOrCreateCart(Long userId) {
        return cartRepository.findByUserId(userId).orElseGet(() -> {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            Cart newCart = Cart.builder().user(user).build();
            return cartRepository.save(newCart);
        });
    }

    private CartDto.CartResponse toResponse(Cart cart) {
        CartDto.CartResponse r = new CartDto.CartResponse();
        r.setId(cart.getId());
        r.setTotalAmount(cart.getTotalAmount());
        r.setTotalItems(cart.getTotalItems());
        List<CartDto.CartItemResponse> items = cart.getItems().stream().map(i -> {
            CartDto.CartItemResponse ir = new CartDto.CartItemResponse();
            ir.setId(i.getId());
            ir.setProductId(i.getProduct().getId());
            ir.setProductName(i.getProduct().getName());
            ir.setProductImage(i.getProduct().getImageUrl());
            ir.setUnitPrice(i.getProduct().getPrice());
            ir.setQuantity(i.getQuantity());
            ir.setSubTotal(i.getSubTotal());
            return ir;
        }).toList();
        r.setItems(items);
        return r;
    }
}
