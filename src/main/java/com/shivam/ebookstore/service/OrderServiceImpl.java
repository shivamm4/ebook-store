package com.shivam.ebookstore.service;

import com.shivam.ebookstore.dto.order.*;
import com.shivam.ebookstore.exception.ResourceNotFoundException;
import com.shivam.ebookstore.model.*;
import com.shivam.ebookstore.repository.*;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepo;
    private final BookRepository bookRepo;
    private final UserRepository userRepo;
    private final CartRepository cartRepo;

    public OrderServiceImpl(
            OrderRepository orderRepo,
            BookRepository bookRepo,
            UserRepository userRepo,
            CartRepository cartRepo) {
        this.orderRepo = orderRepo;
        this.bookRepo = bookRepo;
        this.userRepo = userRepo;
        this.cartRepo = cartRepo;
    }

    private User currentUser() {
        var auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated())
            throw new RuntimeException("User not authenticated");

        Object principal = auth.getPrincipal();
        String email;

        if (principal instanceof UserDetails userDetails) {
            email = userDetails.getUsername();
        } else {
            email = principal.toString();
        }

        return userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found: " + email));
    }

    // Place Order
    @Transactional
    @Override
    public OrderResponse placeOrder(CreateOrderRequest request) {
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item");
        }

        User user = currentUser();

        Order order = new Order();
        order.setUser(user);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus(OrderStatus.PENDING);

        for (CreateOrderRequest.Item reqItem : request.getItems()) {
            Book book = bookRepo.findById(reqItem.getBookId())
                    .orElseThrow(() -> new ResourceNotFoundException("Book not found"));

            if (book.getStock() < reqItem.getQuantity()) {
                throw new IllegalArgumentException("Not enough stock: " + book.getTitle());
            }

            book.setStock(book.getStock() - reqItem.getQuantity());
            bookRepo.save(book);

            OrderItem item = new OrderItem();
            item.setBook(book);
            item.setQuantity(reqItem.getQuantity());
            item.setUnitPrice(book.getPrice());

            // Link item to order before saving
            order.addItem(item);
        }

        // Save after all items are attached
        Order saved = orderRepo.save(order);

        cartRepo.deleteByUser(user);
        return toResponse(saved);
    }


    // Customer → My Orders
    @Override
    public List<OrderResponse> myOrders() {
        User user = currentUser();

        return orderRepo.findByUserIdOrderByOrderDateDesc(user.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Admin → All Orders
    @Override
    public List<OrderResponse> allOrders() {
        return orderRepo.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Update Status
    @Transactional
    @Override
    public OrderResponse updateStatus(Long id, UpdateOrderStatusRequest req) {
        Order order = orderRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        order.setStatus(req.getStatus());
        orderRepo.save(order);

        return toResponse(order);
    }

    // Convert Order → DTO
    private OrderResponse toResponse(Order o) {
        OrderResponse dto = new OrderResponse();
        dto.setId(o.getId());
        dto.setOrderDate(o.getOrderDate());
        dto.setStatus(o.getStatus());

        double total = 0;
        List<OrderItemResponse> items = new ArrayList<>();

        for (OrderItem it : o.getItems()) {
            OrderItemResponse r = new OrderItemResponse();
            r.setBookId(it.getBook().getId());
            r.setTitle(it.getBook().getTitle());
            r.setQuantity(it.getQuantity());
            r.setUnitPrice(it.getUnitPrice());

            total += it.getUnitPrice() * it.getQuantity();
            items.add(r);
        }

        dto.setItems(items);
        dto.setTotalAmount(total);

        return dto;
    }
}
