package com.example.restaurant.management.Repository;

import com.example.restaurant.management.Entity.OrdersItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface OrdersItemRepository extends JpaRepository<OrdersItem, Integer> {
    List<OrdersItem> findByOrderId(Integer ordersId);

    @Query("""
                SELECT oi
                FROM OrdersItem oi
                JOIN FETCH oi.food f
                JOIN FETCH oi.foodVersion fv
                WHERE oi.order.id = :orderId
            """)
    List<OrdersItem> findByOrderIdWithFoodAndVersion(
            @Param("orderId") Integer orderId
    );
}
