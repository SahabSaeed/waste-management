package com.wastemgmt.model;

import com.wastemgmt.exception.InvalidStatusTransitionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PickupPoolTest {

    private User citizen;
    private User collectorA;
    private User collectorB;

    @BeforeEach
    void setUp() {
        Area area = new Area(new City("Rawalpindi"), "Satellite Town");
        citizen = new User("Ali Khan", "ali@test.com", "hash", Role.CITIZEN, area);
        collectorA = new User("Collector A", "a@test.com", "hash", Role.COLLECTOR, area);
        collectorB = new User("Collector B", "b@test.com", "hash", Role.COLLECTOR, area);
    }

    private PickupRequest newRequest() {
        return new PickupRequest(citizen, WasteType.PLASTIC, TimeSlot.EVENING, LocalDate.now(), "House 1");
    }

    @Test
    void suggestedCollectorIsOnlyASuggestion() {
        PickupRequest request = newRequest();
        request.suggestCollector(collectorA);

        // collector B can still take it, and B becomes the collector
        request.accept(collectorB);

        assertEquals(PickupStatus.ACCEPTED, request.getStatus());
        assertEquals(collectorB, request.getAssignedCollector());
    }

    @Test
    void secondCollectorCannotAcceptAnAlreadyAcceptedRequest() {
        PickupRequest request = newRequest();
        request.accept(collectorA);

        assertThrows(InvalidStatusTransitionException.class, () -> request.accept(collectorB));
        assertEquals(collectorA, request.getAssignedCollector());
    }

    @Test
    void cannotSuggestACollectorAfterAcceptance() {
        PickupRequest request = newRequest();
        request.accept(collectorA);

        assertThrows(IllegalStateException.class, () -> request.suggestCollector(collectorB));
    }
}
