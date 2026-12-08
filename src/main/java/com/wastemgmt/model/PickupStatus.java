package com.wastemgmt.model;

/**
 * Lifecycle of a pickup request: PENDING -> ACCEPTED -> COLLECTED.
 * The allowed moves live here, so no other class can skip a step.
 */
public enum PickupStatus {
    PENDING,
    ACCEPTED,
    COLLECTED;

    public boolean canTransitionTo(PickupStatus next) {
        return switch (this) {
            case PENDING -> next == ACCEPTED;
            case ACCEPTED -> next == COLLECTED;
            case COLLECTED -> false;
        };
    }
}
