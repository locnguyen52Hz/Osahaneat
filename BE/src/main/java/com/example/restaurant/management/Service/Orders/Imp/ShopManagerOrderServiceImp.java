package com.example.restaurant.management.Service.Orders.Imp;

import com.example.restaurant.management.Entity.Order;
import com.example.restaurant.management.Entity.OrderStatusHistory;
import com.example.restaurant.management.Entity.OrdersItem;
import com.example.restaurant.management.Entity.Shop;
import com.example.restaurant.management.Enums.ActorType;
import com.example.restaurant.management.Enums.OrdersStatus;
import com.example.restaurant.management.Excetion.InvalidOrderTransitionException;
import com.example.restaurant.management.Excetion.InvalidRequestException;
import com.example.restaurant.management.Payload.Request.UpdateOrderStatusRequest;
import com.example.restaurant.management.Repository.OrderStatusHistoryRepository;
import com.example.restaurant.management.Repository.OrdersItemRepository;
import com.example.restaurant.management.Repository.OrdersRepository;
import com.example.restaurant.management.Repository.ShopsRepository;
import com.example.restaurant.management.Service.Orders.OrdersHelper;
import com.example.restaurant.management.Service.Orders.OrdersService;
import com.example.restaurant.management.Util.JwtHelper;
import com.example.restaurant.management.dto.OrderItemDto;
import com.example.restaurant.management.dto.OrderTimelineItemDto;
import com.example.restaurant.management.dto.OrderTimelineResponseDto;
import com.example.restaurant.management.dto.OrdersDto;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class ShopManagerOrderServiceImp implements OrdersService {


    @Autowired
    ShopsRepository shopsRepository;

    @Autowired
    OrdersRepository ordersRepository;

    @Autowired
    OrdersItemRepository ordersItemRepository;

    @Autowired
    OrderStatusHistoryRepository orderStatusHistoryRepository;

    @Autowired
    OrdersHelper ordersHelper;

    @Autowired
    JwtHelper jwtHelper;

    @Autowired
    private Clock clock;


    @Override
    public OrdersDto getOrderDetails(Integer orderId, Integer userId) {
        Shop shop = shopsRepository.findShopsByManager_Id(userId);
        if (shop == null) {
            throw new RuntimeException("Shop not found");
        }
        Order order = ordersRepository.findOrdersByIdAndShop_Id(orderId, shop.getId());
        if (order == null) {
            throw new RuntimeException("Orders not found");
        }

        OrdersDto ordersDto = new OrdersDto();
        ordersDto.setOrderId(order.getId());

        // customer info
        ordersDto.setPartnerEmail(order.getUser().getEmail());
        ordersDto.setPartnerId(order.getUser().getId());
        ordersDto.setPartnerName(order.getUser().getFullName());

        //location
        ordersDto.setDeliveredTo(order.getDeliveredTo());
        ordersDto.setLatitude(order.getFromLocation().getLatitude());
        ordersDto.setLongitude(order.getFromLocation().getLongitude());
        ordersDto.setPartnerLatitude(order.getToLocation().getLatitude());
        ordersDto.setPartnerLongitude(order.getToLocation().getLongitude());

        //order info
        ordersDto.setNote(order.getNote());
        ordersDto.setCreatedAt(order.getCreatedAt());
        ordersDto.setDistance(order.getDistance());
        ordersDto.setShippingFee(order.getShipFee());
        ordersDto.setSubtotal(order.getSubtotal());
        ordersDto.setTotalAmount(order.getTotalAmount());
        ordersDto.setStatus(order.getStatus().toString());

        return ordersDto;
    }

    @Transactional
    public OrdersDto updateOrderStatus(String authorization, UpdateOrderStatusRequest request) {

        Integer userId = jwtHelper.getUserID(authorization);
        Shop shop = shopsRepository.findShopsByManager_Id(userId);
        if (shop == null) {
            throw new EntityNotFoundException("Shop not found");
        }

        Order order = ordersRepository.findOrdersByIdAndShop_Id(request.getOrderId(), shop.getId());
        if (order == null) {
            throw new EntityNotFoundException("Order not found");
        }
        OrdersStatus currentStatus = order.getStatus();

        if (request.getNextStatus() == OrdersStatus.CANCELLED) {
            throw new InvalidRequestException("Use the cancel endpoint to cancel an order");
        }

        if (request.getNextStatus() != currentStatus.next()) {
            throw new InvalidOrderTransitionException("Invalid status transition");
        }

        OrdersStatus nextStatus = request.getNextStatus();

        Instant now = Instant.now(clock);

        if (nextStatus == OrdersStatus.COMPLETED) {
            order.setCompletedAt(now);
        }

        order.setStatus(nextStatus);
        OrderStatusHistory orderStatusHistory = new OrderStatusHistory();
        orderStatusHistory.setActorType(ActorType.SHOP);
        orderStatusHistory.setActorUserId(userId);
        orderStatusHistory.setToStatus(nextStatus);
        orderStatusHistory.setFromStatus(currentStatus);
        orderStatusHistory.setOrder(order);
        orderStatusHistory.setCreatedAt(now);
        orderStatusHistoryRepository.save(orderStatusHistory);
        ordersRepository.save(order);
        OrdersDto ordersDTO = new OrdersDto();
        ordersDTO.setOrderId(order.getId());
        ordersDTO.setStatus(order.getStatus().toString());
        ordersDTO.setPartnerId(order.getUser().getId());
        ordersDTO.setPartnerName(order.getShop().getShopName());
        return ordersDTO;
    }


    @Override
    public Page<OrdersDto> getPreviousOrders(Integer userId, int page) {
        Shop shop = shopsRepository.findShopsByManager_Id(userId);
        if (shop == null) {
            throw new RuntimeException("Shop not found");
        }

        Pageable pageable = PageRequest.of(page, 10);
        Page<OrdersDto> ordersPage = ordersRepository.findPreviousOrdersForShopManager(shop.getId(), pageable);

        return ordersPage;
    }

    @Override
    public List<OrderItemDto> getListOrderItems(Integer userId, Integer orderId) {
        Shop shop = shopsRepository.findShopsByManager_Id(userId);
        if (shop == null) {
            throw new RuntimeException("Shop not found");
        }
        Order order = ordersRepository.findOrdersByIdAndShop_Id(orderId, shop.getId());
        if (order == null) {
            throw new RuntimeException("Orders not found");
        }
        List<OrdersItem> ordersItems = ordersItemRepository.findByOrderIdWithFoodAndVersion(order.getId());
        List<OrderItemDto> orderItemDtos = new ArrayList<>();
        for (OrdersItem ordersItem : ordersItems) {
            OrderItemDto orderItemDTO = new OrderItemDto();
            orderItemDTO.setFoodId(ordersItem.getFood().getId());
            orderItemDTO.setFoodName(ordersItem.getFood().getName());
            orderItemDTO.setPrice(ordersItem.getFoodVersion().getPrice());
            orderItemDTO.setQuantity(ordersItem.getQuantity());
            orderItemDTO.setImage(ordersItem.getFood().getImage());
            orderItemDtos.add(orderItemDTO);
        }
        return orderItemDtos;
    }

    @Override
    public OrderTimelineResponseDto getOrderTimelineItems(Integer userId, Integer orderId) {

        Shop shop = shopsRepository.findShopsByManager_Id(userId);
        if (shop == null) {
            throw new RuntimeException("Shop not found");
        }
        Order order = ordersRepository.findOrdersByIdAndShop_Id(orderId, shop.getId());
        if (order == null) {
            throw new RuntimeException("Orders not found");
        }

        List<OrderStatusHistory> histories = orderStatusHistoryRepository.findTimelineByOrderId(order.getId());
        List<OrderTimelineItemDto> timeline = new ArrayList<>();
        OrderTimelineResponseDto response = new OrderTimelineResponseDto();

//        for (int i = 0; i < histories.size(); i++) {
//            OrderStatusHistory current = histories.get(i);
//            OrderTimelineItemDto dto = new OrderTimelineItemDto();
//            dto.setStatus(current.getStatus());
//            dto.setStartTime(current.getStartTime());
//            dto.setEndTime(current.getEndTime());
//            if (current.getStatus() == OrdersStatus.CANCELLED && i > 0) {
//                dto.setCancelledFrom(histories.get(i - 1).getStatus());
//
//            }
//            timeline.add(dto);
//        }
        response.setCurrentStatus(order.getStatus());
        response.setStatuses(timeline);


        return response;
    }


}
