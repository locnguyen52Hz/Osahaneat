package com.example.restaurant.management.Payload.Request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.Length;

import java.util.List;

public class OrdersRequest {
    @NotNull
    private Integer shopId;


    @NotBlank
    @Length(max = 100)
    private String idempotencyKey;

    @NotEmpty
    @Valid
    private List<OrdersItemRequest> foods;

    @NotBlank
    @Length(max = 255)
    private String deliveredTo;

    @Length(max = 255)
    private String note;

    @NotNull
    @DecimalMin("-90.0")
    @DecimalMax("90.0")
    private Double fromLatitude;

    @NotNull
    @DecimalMin("-180.0")
    @DecimalMax("180.0")
    private Double fromLongitude;

    public double getFromLatitude() {
        return fromLatitude;
    }

    public void setFromLatitude(double fromLatitude) {
        this.fromLatitude = fromLatitude;
    }

    public double getFromLongitude() {
        return fromLongitude;
    }

    public void setFromLongitude(double fromLongitude) {
        this.fromLongitude = fromLongitude;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public void setIdempotencyKey(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
    }

    public void setFromLatitude(Double fromLatitude) {
        this.fromLatitude = fromLatitude;
    }

    public void setFromLongitude(Double fromLongitude) {
        this.fromLongitude = fromLongitude;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getDeliveredTo() {
        return deliveredTo;
    }

    public void setDeliveredTo(String deliveredTo) {
        this.deliveredTo = deliveredTo;
    }

    public Integer getShopId() {
        return shopId;
    }

    public void setShopId(Integer shopId) {
        this.shopId = shopId;
    }

    public List<OrdersItemRequest> getFoods() {
        return foods;
    }

    public void setFoods(List<OrdersItemRequest> foods) {
        this.foods = foods;
    }
}
