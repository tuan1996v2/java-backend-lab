package com.learning.backend.order.service;

import com.learning.backend.order.dto.CreateOrderRequest;
import com.learning.backend.order.dto.OrderResponse;

public interface OrderService {

    // TODO 3: Khai báo `OrderResponse getOrderDetail(Long id);`
    OrderResponse getOrderDetail(Long id);

    // TODO 6 (Order Nấc 2): Khai báo `OrderResponse createOrder(CreateOrderRequest
    // request);`
    OrderResponse createOrder(CreateOrderRequest request);
}
