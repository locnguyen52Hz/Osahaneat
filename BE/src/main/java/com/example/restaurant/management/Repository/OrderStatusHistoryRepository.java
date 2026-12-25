package com.example.restaurant.management.Repository;


import com.example.restaurant.management.Entity.OrderStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderStatusHistoryRepository extends JpaRepository<OrderStatusHistory, Integer> {

    @Query("""
                SELECT osh
                FROM OrderStatusHistory osh
                WHERE osh.order.id = :orderId
                ORDER BY osh.createdAt
            """)
    List<OrderStatusHistory> findTimelineByOrderId(@Param("orderId") Integer orderId);


    Optional<OrderStatusHistory> findFirstByOrder_IdOrderByCreatedAtDescIdDesc(Integer orderId);
}
