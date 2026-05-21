package com.store.convenience.service;

import com.store.convenience.dto.CartDTO;
import com.store.convenience.request.CartItemRequest;

public interface CartService {
    CartDTO addToCart(String userId, CartItemRequest request);
    CartDTO getCart(String userId);
    CartDTO updateItemQuantity(String userId, Long productId, Integer quantity);
    void removeItem(String userId, Long productId);
    void clearCart(String userId);
}
