package com.shivam.ebookstore.service;

import com.shivam.ebookstore.dto.order.*;
import java.util.List;

public interface OrderService {
    OrderResponse placeOrder(CreateOrderRequest request);
    List<OrderResponse> myOrders();
    List<OrderResponse> allOrders();                   
    OrderResponse updateStatus(Long orderId, UpdateOrderStatusRequest req); 
}
