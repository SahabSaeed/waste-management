package com.wastemgmt.exception;

public class PickupNotFoundException extends RuntimeException {

    public PickupNotFoundException(Long id) {
        super("Pickup request " + id + " was not found");
    }
}
