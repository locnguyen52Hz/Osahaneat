package com.example.restaurant.management.Service.Orders;


import com.example.restaurant.management.dto.*;

import com.example.restaurant.management.Entity.Order;
import com.example.restaurant.management.Enums.OrdersStatus;

import org.springframework.data.domain.Page;


import java.util.List;


public interface OrdersService {
    OrdersDto getOrderDetails(Integer orderId, Integer userId);
    Page<OrdersDto> getPreviousOrders(Integer userId, int page);
    List<OrderItemDto> getListOrderItems(Integer userId, Integer orderId);
    OrderTimelineResponseDto getOrderTimelineItems(Integer userId, Integer orderId);



}
