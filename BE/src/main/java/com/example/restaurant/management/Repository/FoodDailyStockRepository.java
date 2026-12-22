package com.example.restaurant.management.Repository;

import com.example.restaurant.management.Entity.FoodDailyStock;
import com.example.restaurant.management.Entity.FoodDailyStockId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FoodDailyStockRepository extends JpaRepository<FoodDailyStock, FoodDailyStockId> {
}
