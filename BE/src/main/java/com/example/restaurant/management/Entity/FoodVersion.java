package com.example.restaurant.management.Entity;

import jakarta.persistence.*;

import java.util.List;


@Entity
@Table(
        name = "food_versions",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"food_id", "version"}
                )
        }
)
public class FoodVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "food_id", nullable = false)
    private Food food;

    @Column(name = "version", nullable = false)
    private Integer version;

    @Column(name = "price", nullable = false)
    private double price;


    @OneToMany(mappedBy = "foodVersion")
    private List<OrdersItem> orderItems;

    public List<OrdersItem> getOrderItems() {
        return orderItems;
    }

    public void setOrderItems(List<OrdersItem> orderItems) {
        this.orderItems = orderItems;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Food getFood() {
        return food;
    }

    public void setFood(Food food) {
        this.food = food;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }
}



