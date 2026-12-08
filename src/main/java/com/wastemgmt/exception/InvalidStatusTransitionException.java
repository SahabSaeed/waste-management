package com.wastemgmt.exception;

import com.wastemgmt.model.PickupStatus;

public class InvalidStatusTransitionException extends RuntimeException {

    public InvalidStatusTransitionException(PickupStatus from, PickupStatus to) {
        super("A request cannot move from " + from + " to " + to);
    }
}
