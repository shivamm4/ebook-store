package com.shivam.ebookstore.service;

import com.shivam.ebookstore.model.OrderStatus;
import com.shivam.ebookstore.repository.BookRepository;
import com.shivam.ebookstore.repository.CategoryRepository;
import com.shivam.ebookstore.repository.OrderRepository;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Service
public class AdminServiceImpl implements AdminService {

    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;
    private final OrderRepository orderRepository;

    public AdminServiceImpl(BookRepository bookRepository,
                            CategoryRepository categoryRepository,
                            OrderRepository orderRepository) {
        this.bookRepository = bookRepository;
        this.categoryRepository = categoryRepository;
        this.orderRepository = orderRepository;
    }

    @Override
    public Object getDashboardStats() {

        Map<String, Object> stats = new HashMap<>();

        stats.put("totalBooks", bookRepository.count());
        stats.put("totalCategories", categoryRepository.count());
        stats.put("totalOrders", orderRepository.count());

        long delivered = orderRepository.countByStatus(OrderStatus.DELIVERED);  
        long pending = orderRepository.countByStatus(OrderStatus.PENDING);    

        stats.put("deliveredOrders", delivered);
        stats.put("pendingOrders", pending);

        return stats;
    }
}
