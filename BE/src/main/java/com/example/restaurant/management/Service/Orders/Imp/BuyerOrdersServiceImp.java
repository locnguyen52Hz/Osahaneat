package com.example.restaurant.management.Service.Orders.Imp;

import com.example.restaurant.management.Config.TimeConfig;
import com.example.restaurant.management.Entity.*;
import com.example.restaurant.management.Enums.ActorType;
import com.example.restaurant.management.Enums.OrdersStatus;
import com.example.restaurant.management.Payload.Request.*;
import com.example.restaurant.management.Repository.*;
import com.example.restaurant.management.Service.Orders.OrdersHelper;
import com.example.restaurant.management.Service.Orders.OrdersService;
import com.example.restaurant.management.Service.RoutesService;
import com.example.restaurant.management.Util.JwtHelper;
import com.example.restaurant.management.dto.*;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;


@Service
public class BuyerOrdersServiceImp implements OrdersService {



    @Autowired
    JwtHelper jwtHelper;

    @Autowired
    ShopsRepository shopsRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    FoodRepository foodRepository;

    @Autowired
    OrdersRepository ordersRepository;

    @Autowired
    OrdersItemRepository ordersItemRepository;

    @Autowired
    OrderStatusHistoryRepository orderStatusHistoryRepository;

    @Autowired
    CartRepository cartRepository;

    @Autowired
    RoutesService routesService;

    @Autowired
    OrdersHelper ordersHelper;

    @Autowired
    RatingRepository ratingRepository;


    private final Clock clock;
    public BuyerOrdersServiceImp(Clock clock) {
        this.clock = clock;
    }


    @Override
    public OrderTimelineResponseDto getOrderTimelineItems(Integer userId, Integer orderId) {
        return null;
    }


    public OrdersDto buyNow(BuyNowRequest request, String authHeader) {

        OrdersRequest ordersRequest = new OrdersRequest();

        OrdersItemRequest foodRequest = new OrdersItemRequest();
        foodRequest.setFoodId(request.getFoodId());


        if (request.getQuantity() <= 0) {
            throw new RuntimeException("Quantity must be greater than 0");
        }
        foodRequest.setQuantity(request.getQuantity());
        ordersRequest.setFoods(List.of(foodRequest));

        Food food = foodRepository.findFoodById(request.getFoodId());

        ordersRequest.setShopId(food.getShop().getId());
        ordersRequest.setDeliveredTo(request.getDeliveredTo());
        ordersRequest.setNote(request.getNote());
        ordersRequest.setFromLatitude(request.getFromLatitude());
        ordersRequest.setFromLongitude(request.getFromLongitude());
        ordersRequest.setIdempotencyKey(request.getIdempotencyKey());

        return createOrder(ordersRequest, authHeader);
    }

    @Transactional
    public OrdersDto createOrderFromCart(CreateOrderFromCartRequest request, String authHeader) {
        Integer buyerId = jwtHelper.getUserID(authHeader);
        Integer shopId = request.getShopId();

        Cart cart = cartRepository.findCartWithItemsAndFood(buyerId, shopId);
        if (cart == null) {
            throw new RuntimeException("Cart not found");
        }
        List<OrdersItemRequest> ordersItems = new ArrayList<>();
        for (CartItem cartItem : cart.getCartItems()) {
            OrdersItemRequest ordersItem = new OrdersItemRequest();
            ordersItem.setFoodId(cartItem.getFood().getId());
            ordersItem.setQuantity(cartItem.getQuantity());
            ordersItems.add(ordersItem);
        }
        OrdersRequest ordersRequest = new OrdersRequest();
        ordersRequest.setDeliveredTo(request.getDeliveredTo());
        ordersRequest.setShopId(request.getShopId());
        ordersRequest.setNote(request.getNote());
        ordersRequest.setFromLatitude(request.getFromLatitude());
        ordersRequest.setFromLongitude(request.getFromLongitude());
        ordersRequest.setFoods(ordersItems);
        ordersRequest.setIdempotencyKey(request.getIdempotencyKey());
        cartRepository.delete(cart);
        return createOrder(ordersRequest, authHeader);

    }


    @Transactional
    public OrdersDto createOrder(OrdersRequest ordersRequest, String authHeader) {

        Integer buyerId = jwtHelper.getUserID(authHeader);

        User user = userRepository.findUserById(buyerId);
        if (user == null) {
            throw new RuntimeException("User not found");
        }

        Shop shop = shopsRepository.findById(ordersRequest.getShopId()).orElseThrow(()
                -> new EntityNotFoundException("Shop not found"));

        Instant now = Instant.now(clock);
        LocalTime time = now.atZone(TimeConfig.BUSINESS_ZONE).toLocalTime();

        if (!shop.isOpenAt(time)){
            // TODO(order-rewrite): ném ShopClosedException, trả 422 kèm giờ mở
            throw new RuntimeException("Shop is not open at this time");
        }

        // Tạo order
        Order order = new Order();
        order.setUser(user);
        order.setShop(shop);
        order.setDeliveredTo(ordersRequest.getDeliveredTo());
        order.setNote(ordersRequest.getNote());
        order.setFromLocation(new Location(ordersRequest.getFromLongitude(), ordersRequest.getFromLatitude()));
        order.setToLocation(new Location(shop.getLongitude(), shop.getLatitude()));
        order.setCreatedAt(now);
        order.setServiceDate(LocalDate.ofInstant(now, TimeConfig.BUSINESS_ZONE));
        order.setStatus(OrdersStatus.PENDING);
        order.setIdempotencyKey(ordersRequest.getIdempotencyKey());


        OsrmResponse routes = routesService.getRoutes(order.getFromLocation(), order.getToLocation());
        double duration = routes.getRoutes().get(0).getDuration();
        order.setEstimatedDeliveryTime(duration);

        //set khoảng cách
        double distance = routes.getRoutes().get(0).getDistance();
        order.setDistance(distance);
        double shipFee = routesService.calculateShipFee(distance);
        order.setShipFee(shipFee);

        // set status
        OrderStatusHistory orderStatusHistory = new OrderStatusHistory();
        orderStatusHistory.setActorUserId( buyerId);
        orderStatusHistory.setActorType(ActorType.BUYER);
        orderStatusHistory.setToStatus( OrdersStatus.PENDING);
        orderStatusHistory.setCreatedAt(now);
        orderStatusHistory.setOrder(order);
        order.getStatusHistories().add(orderStatusHistory);


        List<Integer> foodIds = ordersRequest.getFoods()
                .stream()
                .map(OrdersItemRequest::getFoodId)
                .toList();

        List<Food> foodList = foodRepository
                .findAllWithCurrentVersionById(foodIds);


        Map<Integer, Food> foodMap = foodList.stream()
                .collect(Collectors.toMap(Food::getId, Function.identity()));

        List<OrdersItem> ordersItems = new ArrayList<>();

        for (OrdersItemRequest foodRequest : ordersRequest.getFoods()) {
            OrdersItem ordersItem = new OrdersItem();

            Food food = Optional.ofNullable(foodMap.get(foodRequest.getFoodId()))
                    .orElseThrow(() -> new EntityNotFoundException("Food not found"));

            if (!food.getShop().getId().equals(shop.getId())) {
                throw new IllegalArgumentException("Food does not belong to this shop");
            }
            ordersItem.setFood(food);
            ordersItem.setQuantity(foodRequest.getQuantity());
            ordersItem.setOrder(order);
            ordersItem.setFoodVersion(food.getCurrentVersion());

            ordersItems.add(ordersItem);
        }
        order.setOrderItems(ordersItems);

        // Tính tiền
        double subTotal = 0;
        for (OrdersItem item : ordersItems) {
            double price = item.getFoodVersion().getPrice();
            int quantity = item.getQuantity();
            double total = price * quantity;
            subTotal += total;
        }
        order.setSubtotal(subTotal);
        order.setTotalAmount(subTotal + shipFee);

        ordersRepository.save(order);

        //Map sang dto
        OrdersDto ordersDTO = new OrdersDto();
        ordersDTO.setPartnerId(order.getUser().getId());
        ordersDTO.setPartnerName(order.getUser().getFullName());
        ordersDTO.setEstimatedDeliveryTime(order.getEstimatedDeliveryTime());
        ordersDTO.setOrderId(order.getId());
        ordersDTO.setNote(order.getNote());
        ordersDTO.setDeliveredTo(order.getDeliveredTo());
//        ordersDTO.setStatus(orderStatusHistory.getStatus().toString());
        ordersDTO.setSubtotal(order.getSubtotal());
        ordersDTO.setDistance(order.getDistance());
        ordersDTO.setShippingFee(order.getShipFee());
        ordersDTO.setCreatedAt(order.getCreatedAt());
        ordersDTO.setTotalAmount(order.getTotalAmount());
        ordersDTO.setFoods(ordersHelper.mapOrderItems(ordersItems));

        return ordersDTO;
    }


    @Override
    @Transactional
    public OrdersDto updateOrderStatus(OrdersStatus newStatus, Order orders) {

        OrdersDto ordersDTO = new OrdersDto();

        // 1. Lấy current status trong transaction
//        OrderStatusHistory currentStatus = orderStatusHistoryRepository.findCurrentStatus(orders.getId());

        // 2. Validate
//        if (currentStatus.getStatus().equals(OrdersStatus.PENDING) && newStatus.equals(OrdersStatus.CANCELLED)) {
//
//            // 3. Apply change (chỉ modify memory)
//            ordersHelper.applyNewStatus(orders, currentStatus, newStatus);
//
//            //  4. SAVE
//            orders.setStatus(newStatus);
//            ordersRepository.save(orders);
//
//            // 5. Build DTO
//            ordersDTO.setPartnerName(orders.getShop().getShopName());
//            ordersDTO.setPartnerId(orders.getShop().getManager().getId());
//
//            List<OrdersItem> ordersItems = ordersItemRepository.findByOrderId(orders.getId());
//
//            ordersDTO.setFoods(ordersHelper.mapOrderItems(ordersItems));
//            ordersDTO.setOrderId(orders.getId());
//            ordersDTO.setStatus(newStatus.toString());
//
//        } else {
//            throw new IllegalStateException("Update failed");
//        }

        return ordersDTO;
    }

    public OrdersDto getShippingFee(OrdersRequest ordersRequest) {
        OrdersDto ordersDTO;
        ordersDTO = ordersHelper.calculateOrderPrice(ordersRequest);
        return ordersDTO;
    }

    @Override
    public List<OrderItemDto> getListOrderItems(Integer userId, Integer orderId) {
        Order order = ordersRepository.findOrdersByIdAndUserId(orderId, userId);
        if (order == null) {
            throw new RuntimeException("Orders not found");
        }
        List<OrdersItem> ordersItems = ordersItemRepository.findByOrderIdWithFoodAndVersion(order.getId());
        List<OrderItemDto> orderItemDtoList = new ArrayList<>();
        for (OrdersItem ordersItem : ordersItems) {
            OrderItemDto orderItemDTO = new OrderItemDto();
            orderItemDTO.setFoodName(ordersItem.getFood().getName());
            orderItemDTO.setQuantity(ordersItem.getQuantity());
            orderItemDTO.setFoodId(ordersItem.getFood().getId());
            orderItemDTO.setPrice(ordersItem.getFoodVersion().getPrice());
            orderItemDtoList.add(orderItemDTO);

        }
        return orderItemDtoList;
    }

    @Override
    public Page<OrdersDto> getPreviousOrders(Integer userId, int page) {
        User user = userRepository.findUserById(userId);
        if (user == null) {
            throw new RuntimeException("User not found");
        }
        Pageable pageable = PageRequest.of(page, 9);
        return ordersRepository.findPreviousOrdersForBuyer(user.getId(), pageable);
    }


    public Page<OrderTimeLineDto> getActiveOrdersWithPage(String authorization, int page) {
        Integer userId = jwtHelper.getUserID(authorization);
        User user = userRepository.findUserById(userId);
        if (user == null) {
            throw new RuntimeException("User not found");
        }
        Pageable pageable = PageRequest.of(page, 9);
        Page<Integer> orderIdPage = ordersRepository.getActiveOrderIdsByUserId(userId, pageable);
        List<Integer> orderIds = orderIdPage.getContent();

        if (orderIds.isEmpty()) {
            return Page.empty(pageable);
        }

        List<OrderTimeLineRowDto> rows = ordersRepository.getTimelineRowsByOrderIds(orderIds);

        List<OrderTimeLineDto> content = ordersHelper.groupOrders(rows);

        return new PageImpl<>(content, pageable, orderIdPage.getTotalElements());
    }


    @Transactional
    public Integer createRating(CreateRatingRequest createRatingRequest, String authHeader) {
        Integer userId = jwtHelper.getUserID(authHeader);
        Order orders = ordersRepository.findOrderById(createRatingRequest.getOrderId());

        //validate
        if (orders == null) {
            throw new RuntimeException("Orders not found");
        }
        if (!orders.getUser().getId().equals(userId)) {
            throw new RuntimeException("You are not authorized to rate this order");
        }
        if (!orders.getStatus().equals(OrdersStatus.COMPLETED)) {
            throw new RuntimeException("You can only rate completed orders");
        }
        if (ratingRepository.existsRatingByOrder_Id(orders.getId())) {
            throw new RuntimeException("You have already rated this order");
        }

        // lấy shop
        Shop shop = shopsRepository.findById(orders.getShop().getId()).orElseThrow(() -> new EntityNotFoundException("Shop not found"));

        // tạo rating
        Rating rating = new Rating();
        rating.setOrder(orders);
        rating.setRating(createRatingRequest.getRating());
        rating.setUser(userRepository.findUserById(userId));
        rating.setShop(shop);
        ratingRepository.save(rating);

        // update shop
        int count = shop.getRatingCount();
        double avg = shop.getRatingAvg();

        double newAvg = (avg * count + createRatingRequest.getRating()) / (count + 1);
        shop.setRatingAvg(newAvg);
        shop.setRatingCount(count + 1);
        Integer orderRating = rating.getRating();

        shopsRepository.save(shop);
        return orderRating;
    }
    @Override
    public OrdersDto getOrderDetails(Integer orderId, Integer userId) {
        return null;
    }

}
