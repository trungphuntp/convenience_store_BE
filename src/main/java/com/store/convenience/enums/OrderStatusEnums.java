package com.store.convenience.enums;

public enum OrderStatusEnums {
    PENDING,
    CREATED,   // legacy - giữ để tương thích dữ liệu cũ
    CONFIRMED,
    PAID,
    CANCELLED;

    public boolean canTransitionTo(OrderStatusEnums next) {
        return switch (this) {
            case PENDING, CREATED -> next == CONFIRMED || next == CANCELLED;
            case CONFIRMED        -> next == PAID || next == CANCELLED;
            case PAID, CANCELLED  -> false;
        };
    }
}
