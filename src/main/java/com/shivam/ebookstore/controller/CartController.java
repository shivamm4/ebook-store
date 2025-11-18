package com.shivam.ebookstore.controller;

import com.shivam.ebookstore.dto.ApiResponse;
import com.shivam.ebookstore.dto.cart.AddToCartRequest;
import com.shivam.ebookstore.dto.cart.CartItemResponse;
import com.shivam.ebookstore.service.CartService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
@CrossOrigin(origins = "http://localhost:4200")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping("/add")
    public ResponseEntity<ApiResponse> addToCart(@RequestBody AddToCartRequest req) {
        cartService.addToCart(req);
        return ResponseEntity.ok(new ApiResponse(true, "Item added to cart successfully"));
    }

    @GetMapping
    public ResponseEntity<List<CartItemResponse>> viewCart() {
        return ResponseEntity.ok(cartService.viewCart());
    }

    @PutMapping("/update")
    public ResponseEntity<ApiResponse> updateCart(@RequestBody AddToCartRequest req) {
        cartService.updateQuantity(req);
        return ResponseEntity.ok(new ApiResponse(true, "Cart updated successfully"));
    }

    @DeleteMapping("/remove/{bookId}")
    public ResponseEntity<ApiResponse> removeFromCart(@PathVariable Long bookId) {
        cartService.removeFromCart(bookId);
        return ResponseEntity.ok(new ApiResponse(true, "Item removed from cart successfully"));
    }
}
