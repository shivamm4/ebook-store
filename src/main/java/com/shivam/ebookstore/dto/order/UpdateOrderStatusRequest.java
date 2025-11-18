package com.shivam.ebookstore.dto.order;

import com.shivam.ebookstore.model.OrderStatus;

public class UpdateOrderStatusRequest {
    private OrderStatus status;
    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }
}
