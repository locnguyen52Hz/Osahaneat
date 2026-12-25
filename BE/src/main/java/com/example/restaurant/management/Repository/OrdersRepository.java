package com.example.restaurant.management.Repository;

import com.example.restaurant.management.dto.OrderTimeLineRowDto;
import com.example.restaurant.management.dto.OrdersDto;
import com.example.restaurant.management.Entity.Order;
import com.example.restaurant.management.Enums.OrdersStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrdersRepository extends JpaRepository<Order, Integer>, JpaSpecificationExecutor<Order> {


    @Query("""
            SELECT new com.example.restaurant.management.dto.OrdersDto(
                od.id,
                od.totalAmount,
                od.status,
                od.note,
                od.createdAt,
                od.deliveredTo,
                od.shipFee,
                od.subtotal,
                od.distance,
                s.id,
                s.shopName,
                s.latitude,
                s.longitude,
                r.rating
            )
            FROM Order od
            JOIN od.user usr
            JOIN od.shop s
            LEFT JOIN Rating r on r.order.id = od.id
            WHERE usr.id = :userID
              AND od.status in ('COMPLETED', 'CANCELLED')
            ORDER BY od.id DESC
            """)
    Page<OrdersDto> findPreviousOrdersForBuyer(@Param("userID") Integer userId, Pageable pageable);

    Order findOrdersByIdAndUserId(Integer ordersId, Integer userId);

    Order findOrdersByIdAndShop_Id(int id, int shopsId);

    Order findOrderById(@Param("ordersId") Integer ordersId);

    @Query("""
                SELECT new com.example.restaurant.management.dto.OrdersDto(
                od.id,
                od.totalAmount,
                od.status,
                od.note,
                od.createdAt,
                od.deliveredTo,
                od.shipFee,
                od.subtotal,
                od.distance,
                usr.id,
                usr.fullName
            )
            FROM Order od
            JOIN od.user usr
            JOIN od.shop s
            WHERE od.shop.id = :shopId
              AND od.status in ('COMPLETED', 'CANCELLED')
            ORDER BY od.id DESC
            """)
    Page<OrdersDto> findPreviousOrdersForShopManager(@Param("shopId") Integer shopId, Pageable pageable);


    @Query("""
            SELECT o.id
            FROM Order o
            JOIN o.user u
            WHERE u.id = :userId
              AND o.status NOT IN ('COMPLETED', 'CANCELLED')
            ORDER BY o.id DESC
            """)
    Page<Integer> getActiveOrderIdsByUserId(
            @Param("userId") Integer userId,
            Pageable pageable
    );


    @Query("""
                SELECT new com.example.restaurant.management.dto.OrderTimeLineRowDto(
                    o.id,
                    u.id,
                    o.totalAmount,
                    o.note,
                    o.deliveredTo,
                    o.shipFee,
                    o.subtotal,
                    o.distance,
                    s.id,
                    s.shopName,
                    s.address,
                    o.status,
                    osh.fromStatus,
                    osh.toStatus,
                    osh.createdAt,
                    o.fromLocation.latitude,
                    o.fromLocation.longitude,
                    o.toLocation.latitude,
                    o.toLocation.longitude,
                    o.createdAt,
                    o.estimatedDeliveryTime
                )
                FROM Order o
                JOIN o.user u
                JOIN o.shop s
                JOIN OrderStatusHistory osh
                    ON osh.order.id = o.id
                WHERE o.id IN :orderIds
                ORDER BY o.id DESC, osh.createdAt ASC, osh.id ASC
            """)
    List<OrderTimeLineRowDto> getTimelineRowsByOrderIds(
            @Param("orderIds") List<Integer> orderIds
    );


}
