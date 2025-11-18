package com.shivam.ebookstore.repository;

import com.shivam.ebookstore.model.Order;
import com.shivam.ebookstore.model.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUserIdOrderByOrderDateDesc(Long userId);

    long countByStatus(OrderStatus status);   
}
