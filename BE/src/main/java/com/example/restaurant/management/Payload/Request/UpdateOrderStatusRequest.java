package com.example.restaurant.management.Payload.Request;
import com.example.restaurant.management.Enums.OrdersStatus;
import jakarta.validation.constraints.NotNull;

public class UpdateOrderStatusRequest {

    @NotNull
    private Integer orderId;

    @NotNull
    private OrdersStatus nextStatus;

    public Integer getOrderId() {
        return orderId;
    }

    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }

    public OrdersStatus getNextStatus() {
        return nextStatus;
    }

    public void setNextStatus(OrdersStatus nextStatus) {
        this.nextStatus = nextStatus;
    }

}
