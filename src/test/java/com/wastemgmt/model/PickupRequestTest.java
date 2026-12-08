package com.wastemgmt.model;

import com.wastemgmt.exception.InvalidStatusTransitionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PickupRequestTest {

    private User citizen;
    private User collector;

    @BeforeEach
    void setUp() {
        Area area = new Area(new City("Lahore"), "Johar Town");
        citizen = new User("Ali Khan", "ali@test.com", "hash", Role.CITIZEN, area);
        collector = new User("Sara Ahmed", "sara@test.com", "hash", Role.COLLECTOR, area);
    }

    private PickupRequest requestOn(LocalDate date) {
        return new PickupRequest(citizen, WasteType.PLASTIC, TimeSlot.MORNING, date, "House 1, Street 2");
    }

    @Test
    void newRequestIsPendingAndUsesCitizenArea() {
        PickupRequest request = requestOn(LocalDate.now());

        assertEquals(PickupStatus.PENDING, request.getStatus());
        assertEquals(citizen.getArea(), request.getArea());
        assertNull(request.getAssignedCollector());
        assertNull(request.getWeightKg());
    }

    @Test
    void acceptSetsCollectorAndStatus() {
        PickupRequest request = requestOn(LocalDate.now());

        request.accept(collector);

        assertEquals(PickupStatus.ACCEPTED, request.getStatus());
        assertEquals(collector, request.getAssignedCollector());
    }

    @Test
    void cannotCollectBeforeAccepting() {
        PickupRequest request = requestOn(LocalDate.now());

        assertThrows(InvalidStatusTransitionException.class, () -> request.markCollected(5));
    }

    @Test
    void cannotAcceptTwice() {
        PickupRequest request = requestOn(LocalDate.now());
        request.accept(collector);

        assertThrows(InvalidStatusTransitionException.class, () -> request.accept(collector));
    }

    @Test
    void weightMustBePositive() {
        PickupRequest request = requestOn(LocalDate.now());
        request.accept(collector);

        assertThrows(IllegalArgumentException.class, () -> request.markCollected(0));
        assertThrows(IllegalArgumentException.class, () -> request.markCollected(-3));
    }

    @Test
    void cannotCollectBeforeScheduledDate() {
        PickupRequest request = requestOn(LocalDate.now().plusDays(1));
        request.accept(collector);

        assertThrows(IllegalStateException.class, () -> request.markCollected(5));
    }

    @Test
    void collectingOnScheduledDateStoresWeightAndTime() {
        PickupRequest request = requestOn(LocalDate.now());
        request.accept(collector);

        request.markCollected(4.5);

        assertEquals(PickupStatus.COLLECTED, request.getStatus());
        assertEquals(4.5, request.getWeightKg().doubleValue(), 1e-9);
        assertNotNull(request.getCompletedAt());
    }

    @Test
    void pickupStatusAllowsOnlyForwardMoves() {
        assertTrue(PickupStatus.PENDING.canTransitionTo(PickupStatus.ACCEPTED));
        assertFalse(PickupStatus.PENDING.canTransitionTo(PickupStatus.COLLECTED));
        assertFalse(PickupStatus.COLLECTED.canTransitionTo(PickupStatus.PENDING));
    }
}
