package com.shivam.ebookstore.service;

import com.shivam.ebookstore.dto.cart.AddToCartRequest;
import com.shivam.ebookstore.dto.cart.CartItemResponse;

import java.util.List;

public interface CartService {
    void addToCart(AddToCartRequest request);
    List<CartItemResponse> viewCart();
    void updateQuantity(AddToCartRequest request);   
    void removeFromCart(Long bookId);
}
