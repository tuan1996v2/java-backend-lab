package com.learning.backend.order.service;

import com.learning.backend.common.dto.PageResponse;
import com.learning.backend.order.dto.CreateOrderRequest;
import com.learning.backend.order.dto.OrderFilterRequest;
import com.learning.backend.order.dto.OrderResponse;
import org.springframework.data.domain.Pageable;

public interface OrderService {

    // TODO 3: Khai báo `OrderResponse getOrderDetail(Long id);`
    OrderResponse getOrderDetail(Long id);

    // TODO 6 (Order Nấc 2): Khai báo `OrderResponse createOrder(CreateOrderRequest
    // request);`
    OrderResponse createOrder(CreateOrderRequest request);

    // TODO 2 (Tự lực): Khai báo `PageResponse<OrderResponse>
    // getOrders(OrderFilterRequest filter, Pageable pageable);`
    PageResponse<OrderResponse> getOrders(OrderFilterRequest filterRequest, Pageable pageable);
}
