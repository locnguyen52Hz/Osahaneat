package com.example.restaurant.management.Enums;

import java.util.EnumSet;
import java.util.Set;

public enum CancellationReasonCode {

    // rule hủy đơn BUYER
    BUYER_CHANGED_MIND(ActorType.BUYER, false, OrdersStatus.PENDING),
    BUYER_ORDERED_BY_MISTAKE(ActorType.BUYER, false, OrdersStatus.PENDING),
    BUYER_OTHER(ActorType.BUYER, true, OrdersStatus.PENDING),

    // rule hủy đơn SHOP
    //PENDING/ PROCESSING
    SHOP_OUT_OF_STOCK(ActorType.SHOP, false, OrdersStatus.PENDING, OrdersStatus.PROCESSING),
    SHOP_CLOSED_EARLY(ActorType.SHOP, false, OrdersStatus.PENDING),
    SHOP_OVERLOADED(ActorType.SHOP, false, OrdersStatus.PENDING),
    SHOP_OUT_OF_DELIVERY_AREA(ActorType.SHOP, false, OrdersStatus.PENDING),

    //PROCESSING
    SHOP_KITCHEN_INCIDENT(ActorType.SHOP, false, OrdersStatus.PROCESSING),
    SHOP_UNDERSTAFFED(ActorType.SHOP, false, OrdersStatus.PROCESSING),

    //SHIPPING
    SHOP_RECIPIENT_UNREACHABLE(ActorType.SHOP, false, OrdersStatus.SHIPPING),
    SHOP_RECIPIENT_REFUSED(ActorType.SHOP, false, OrdersStatus.SHIPPING),
    SHOP_ADDRESS_NOT_FOUND(ActorType.SHOP, false, OrdersStatus.SHIPPING),
    SHOP_DELIVERY_INCIDENT(ActorType.SHOP, false, OrdersStatus.SHIPPING),

    SHOP_OTHER(ActorType.SHOP, true, OrdersStatus.PENDING, OrdersStatus.PROCESSING, OrdersStatus.SHIPPING),

    SYSTEM_NO_RESPONSE(ActorType.SYSTEM, false, OrdersStatus.PENDING);
    private final ActorType actor;
    private final boolean noteRequired;
    private final Set<OrdersStatus> allowedFrom;

    CancellationReasonCode(ActorType actor, boolean noteRequired,
                           OrdersStatus first, OrdersStatus... rest) {
        this.actor = actor;
        this.noteRequired = noteRequired;
        this.allowedFrom = EnumSet.of(first, rest);
    }

    public boolean allows(ActorType actor, OrdersStatus from) {
        return this.actor == actor && allowedFrom.contains(from);
    }

    public boolean isNoteRequired() {
        return noteRequired;
    }
}
