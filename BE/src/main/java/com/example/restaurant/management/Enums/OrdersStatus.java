package com.example.restaurant.management.Enums;

public enum OrdersStatus {
    PENDING,// chờ xác nhận
    PROCESSING,// đang thực hiện
    SHIPPING, // đang vận chuyển
    COMPLETED, //hoàn thành
    CANCELLED; // hủy

    public OrdersStatus next() {
        return switch (this) {
            case PENDING -> PROCESSING;
            case PROCESSING -> SHIPPING;
            case SHIPPING -> COMPLETED;
            default -> null;   // COMPLETED, CANCELLED: trạng thái cuối
        };
    }
}
