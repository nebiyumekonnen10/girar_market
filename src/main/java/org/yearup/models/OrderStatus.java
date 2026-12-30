package org.yearup.models;

public enum OrderStatus {

    NEW,
    ACCEPTED,
    PREPARING,
    READY,
    COMPLETED;

    public boolean canTransitionTo(OrderStatus next) {

        if (next == null) {
            return false;
        }

        return switch (this) {
            case NEW -> next == ACCEPTED;
            case ACCEPTED -> next == PREPARING;
            case PREPARING -> next == READY;
            case READY -> next == COMPLETED;
            case COMPLETED -> false;
        };
    }
}
