package com.shivam.ebookstore.service;

import com.shivam.ebookstore.dto.cart.AddToCartRequest;
import com.shivam.ebookstore.dto.cart.CartItemResponse;
import com.shivam.ebookstore.exception.ResourceNotFoundException;
import com.shivam.ebookstore.model.Book;
import com.shivam.ebookstore.model.Cart;
import com.shivam.ebookstore.model.User;
import com.shivam.ebookstore.repository.BookRepository;
import com.shivam.ebookstore.repository.CartRepository;
import com.shivam.ebookstore.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepo;
    private final BookRepository bookRepo;
    private final UserRepository userRepo;

    public CartServiceImpl(CartRepository cartRepo, BookRepository bookRepo, UserRepository userRepo) {
        this.cartRepo = cartRepo;
        this.bookRepo = bookRepo;
        this.userRepo = userRepo;
    }

    private User currentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    @Transactional
    @Override
    public void addToCart(AddToCartRequest req) {
        User user = currentUser();
        Book book = bookRepo.findById(req.getBookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book not found"));

        Cart cartItem = cartRepo.findByUserAndBook(user, book)
                .orElse(new Cart(user, book, 0));

        cartItem.setQuantity(cartItem.getQuantity() + req.getQuantity());
        cartRepo.save(cartItem);
    }

    @Override
    public List<CartItemResponse> viewCart() {
        User user = currentUser();
        return cartRepo.findByUser(user)
                .stream()
                .map(c -> {
                    CartItemResponse res = new CartItemResponse();
                    res.setBookId(c.getBook().getId());
                    res.setTitle(c.getBook().getTitle());
                    res.setPrice(c.getBook().getPrice());
                    res.setQuantity(c.getQuantity());
                    res.setSubtotal(c.getBook().getPrice() * c.getQuantity());
                    return res;
                })
                .collect(Collectors.toList());
    }

    @Transactional
    @Override
    public void updateQuantity(AddToCartRequest req) {
        User user = currentUser();

        Book book = bookRepo.findById(req.getBookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book not found"));

        Cart item = cartRepo.findByUserAndBook(user, book)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found in cart"));

        if (req.getQuantity() <= 0) {
            cartRepo.delete(item);
            return;
        }

        item.setQuantity(req.getQuantity());
        cartRepo.save(item);
    }

    @Transactional
    @Override
    public void removeFromCart(Long bookId) {
        User user = currentUser();
        Book book = bookRepo.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found"));

        Cart item = cartRepo.findByUserAndBook(user, book)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found in cart"));

        cartRepo.delete(item);
    }
}
