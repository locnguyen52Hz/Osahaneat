package com.example.restaurant.management.Entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;


import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

@Embeddable
public class FoodDailyStockId implements Serializable {
    @Column(name = "food_id")
    private Integer foodId;
    @Column(name = "service_date")
    private LocalDate serviceDate;

    public FoodDailyStockId() {

    }

    public Integer getFoodId() {
        return foodId;
    }

    public void setFoodId(Integer foodId) {
        this.foodId = foodId;
    }

    public LocalDate getServiceDate() {
        return serviceDate;
    }

    public void setServiceDate(LocalDate serviceDate) {
        this.serviceDate = serviceDate;
    }

    public FoodDailyStockId(Integer foodId, LocalDate serviceDate) {
        this.foodId = foodId;
        this.serviceDate = serviceDate;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof FoodDailyStockId that)) return false;
        return Objects.equals(foodId, that.foodId) && Objects.equals(serviceDate, that.serviceDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(foodId, serviceDate);
    }
}
