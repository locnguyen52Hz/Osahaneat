package com.example.restaurant.management.Entity;


import jakarta.persistence.*;

@Entity
@Table(name = "food_daily_stock")
public class FoodDailyStock {
    @EmbeddedId
    private FoodDailyStockId id;

    @MapsId("foodId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "food_id")
    private Food food;

    @Column(name = "reserved", nullable = false)
    private int reserved;

    @Column(name = "capacity_override")
    private Integer capacityOverride;

    public FoodDailyStockId getId() {
        return id;
    }

    public void setId(FoodDailyStockId id) {
        this.id = id;
    }

    public Food getFood() {
        return food;
    }

    public void setFood(Food food) {
        this.food = food;
    }

    public int getReserved() {
        return reserved;
    }

    public void setReserved(int reserved) {
        this.reserved = reserved;
    }

    public Integer getCapacityOverride() {
        return capacityOverride;
    }

    public void setCapacityOverride(Integer capacityOverride) {
        this.capacityOverride = capacityOverride;
    }
}
