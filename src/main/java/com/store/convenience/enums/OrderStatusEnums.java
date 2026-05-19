package com.store.convenience.enums;

public enum OrderStatusEnums {
    CREATED,
    PAID,
    CANCELLED;

    public boolean canTransitionTo(OrderStatusEnums next) {
        return switch (this) {
            case CREATED -> next == PAID || next == CANCELLED;
            case PAID -> next == CANCELLED;
            case CANCELLED -> false;
        };
    }
}
