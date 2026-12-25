package com.example.restaurant.management.Entity;

import com.example.restaurant.management.Enums.ActorType;
import com.example.restaurant.management.Enums.CancellationReasonCode;
import com.example.restaurant.management.Enums.OrdersStatus;
import com.example.restaurant.management.dto.Location;
import jakarta.persistence.*;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrdersItem> orderItems;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, updatable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shop_id", nullable = false, updatable = false)
    private Shop shop;

    @Column(name = "delivered_to", nullable = false, updatable = false, length = 255)
    private String deliveredTo;

    @Column(name = "estimated_delivery_time", nullable = false, updatable = false)
    private double estimatedDeliveryTime;

    // FROM LOCATION
    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "latitude", column = @Column(name = "from_lat", nullable = false, updatable = false)),
            @AttributeOverride(name = "longitude", column = @Column(name = "from_longitude", nullable = false, updatable = false))
    })
    private Location fromLocation;

    // TO LOCATION
    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "latitude", column = @Column(name = "to_lat", nullable = false, updatable = false)),
            @AttributeOverride(name = "longitude", column = @Column(name = "to_longitude", nullable = false, updatable = false)),
    })
    private Location toLocation;

    @Column(name = "distance", nullable = false, updatable = false)
    private double distance;

    @Column(name = "note", length = 255)
    private String note;

    @Column(name = "total_amount", nullable = false, updatable = false)
    @PositiveOrZero(message = "Total amount must be greater than or equal to 0")
    private double totalAmount;

    @Column(name = "subtotal", nullable = false, updatable = false)
    private double subtotal;

    @Column(name = "shipping_fee", nullable = false)
    @PositiveOrZero(message = "Shipping fee must be greater than or equal to 0")
    private double shipFee;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private OrdersStatus status;

    @Column(name = "idempotency_key", length = 100, nullable = false, updatable = false)
    private String idempotencyKey;

    @Column(name = "service_date", nullable = false, updatable = false)
    private LocalDate serviceDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "cancelled_by", length = 20)
    private ActorType cancelledBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "cancellation_reason_code", length = 50)
    private CancellationReasonCode cancellationReasonCode;

    @Column(name = "cancellation_note", length = 500)
    private String cancellationNote;

    @Column(name = "completed_at")
    private Instant completedAt;


    @OneToMany(mappedBy = "order", cascade = CascadeType.PERSIST)
    private List<OrderStatusHistory> statusHistories = new ArrayList<>();

    @Version
    @Column(nullable = false)
    private Integer version;

    // ================= GETTER / SETTER =================

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public List<OrdersItem> getOrderItems() {
        return orderItems;
    }

    public void setOrderItems(List<OrdersItem> orderItems) {
        this.orderItems = orderItems;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public void setShop(Shop shop) {
        this.shop = shop;
    }

    public double getEstimatedDeliveryTime() {
        return estimatedDeliveryTime;
    }

    public void setEstimatedDeliveryTime(double estimatedDeliveryTime) {
        this.estimatedDeliveryTime = estimatedDeliveryTime;
    }

    public String getDeliveredTo() {
        return deliveredTo;
    }

    public void setDeliveredTo(String deliveredTo) {
        this.deliveredTo = deliveredTo;
    }

    public OrdersStatus getStatus() {
        return status;
    }

    public void setStatus(OrdersStatus status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Location getFromLocation() {
        return fromLocation;
    }

    public void setFromLocation(Location fromLocation) {
        this.fromLocation = fromLocation;
    }

    public Location getToLocation() {
        return toLocation;
    }

    public void setToLocation(Location toLocation) {
        this.toLocation = toLocation;
    }

    public double getDistance() {
        return distance;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public Shop getShop() {
        return shop;
    }

    public void setDistance(double distance) {
        this.distance = distance;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    public double getShipFee() {
        return shipFee;
    }

    public void setShipFee(double shipFee) {
        this.shipFee = shipFee;
    }

    public List<OrderStatusHistory> getStatusHistories() {
        return statusHistories;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public void setIdempotencyKey(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
    }

    public LocalDate getServiceDate() {
        return serviceDate;
    }

    public void setServiceDate(LocalDate serviceDate) {
        this.serviceDate = serviceDate;
    }

    public ActorType getCancelledBy() {
        return cancelledBy;
    }

    public void setCancelledBy(ActorType cancelledBy) {
        this.cancelledBy = cancelledBy;
    }

    public CancellationReasonCode getCancellationReasonCode() {
        return cancellationReasonCode;
    }

    public void setCancellationReasonCode(CancellationReasonCode cancellationReasonCode) {
        this.cancellationReasonCode = cancellationReasonCode;
    }

    public String getCancellationNote() {
        return cancellationNote;
    }

    public void setCancellationNote(String cancellationNote) {
        this.cancellationNote = cancellationNote;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(Instant completedAt) {
        this.completedAt = completedAt;
    }

    public void setStatusHistories(List<OrderStatusHistory> statusHistories) {
        this.statusHistories = statusHistories;
    }
}