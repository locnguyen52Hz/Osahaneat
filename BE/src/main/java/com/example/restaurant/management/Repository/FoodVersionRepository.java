package com.example.restaurant.management.Repository;

import com.example.restaurant.management.Entity.FoodVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FoodVersionRepository  extends JpaRepository<FoodVersion, Integer> {
    FoodVersion findFoodVersionByFood_IdAndVersion(Integer foodId, Integer version);

}
