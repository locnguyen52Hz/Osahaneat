
package com.example.restaurant.management.Entity;

import com.example.restaurant.management.Enums.ActorType;
import com.example.restaurant.management.Enums.CancellationReasonCode;
import com.example.restaurant.management.Enums.OrdersStatus;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "order_status_history")
public class OrderStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Enumerated(EnumType.STRING)
    @Column(name = "from_status")
    private OrdersStatus fromStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "to_status", nullable = false)
    private OrdersStatus toStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "actor_type")
    private ActorType actorType;

    @Column(name = "actor_user_id")
    private Integer actorUserId;

    @Enumerated(EnumType.STRING)
    @Column(name = "cancellation_reason_code")
    private CancellationReasonCode cancellationReasonCode;

    @Column(name = "cancellation_note", length = 500)
    private String cancellationNote;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    // Getters and Setters

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public OrdersStatus getFromStatus() {
        return fromStatus;
    }

    public void setFromStatus(OrdersStatus fromStatus) {
        this.fromStatus = fromStatus;
    }

    public OrdersStatus getToStatus() {
        return toStatus;
    }

    public void setToStatus(OrdersStatus toStatus) {
        this.toStatus = toStatus;
    }

    public ActorType getActorType() {
        return actorType;
    }

    public void setActorType(ActorType actorType) {
        this.actorType = actorType;
    }

    public Integer getActorUserId() {
        return actorUserId;
    }

    public void setActorUserId(Integer actorUserId) {
        this.actorUserId = actorUserId;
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

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }


}
