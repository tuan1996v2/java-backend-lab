package com.learning.backend.order.service;

import com.learning.backend.common.dto.PageResponse;
import com.learning.backend.order.dto.CreateOrderItemRequest;
import com.learning.backend.order.dto.CreateOrderRequest;
import com.learning.backend.order.dto.OrderFilterRequest;
import com.learning.backend.order.dto.OrderResponse;
import org.springframework.data.domain.Pageable;

public interface OrderService {

    // TODO 3: Khai báo `OrderResponse getOrderDetail(Long id);`
    OrderResponse getOrderDetail(Long id);

    // TODO 6 (Order Nấc 2): Khai báo `OrderResponse createOrder(CreateOrderRequest
    // request);`
    OrderResponse createOrder(CreateOrderRequest request, String deviceToken);

    // TODO 2 (Tự lực): Khai báo `PageResponse<OrderResponse>
    // getOrders(OrderFilterRequest filter, Pageable pageable);`
    PageResponse<OrderResponse> getOrders(OrderFilterRequest filterRequest, Pageable pageable);

    // TODO 5 (Luyện tập thêm): Khai báo `OrderResponse addItemToOrder(Long orderId,
    // CreateOrderItemRequest request);`

    OrderResponse addItemToOrder(Long orderId, CreateOrderItemRequest request, String deviceToken);

    OrderResponse requestPayment(Long orderId, String deviceToken);

    OrderResponse cancelOrderItem(Long orderId, Long itemId, String deviceToken);

    OrderResponse cancelOrder(Long orderId, String deviceToken);
}
