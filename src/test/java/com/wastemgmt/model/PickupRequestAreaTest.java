package com.wastemgmt.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PickupRequestAreaTest {

    private final City city = new City("Rawalpindi");
    private final Area home = new Area(city, "Satellite Town");
    private final Area other = new Area(city, "Adiala Road");
    private final User citizen = new User("Ali Khan", "ali@test.com", "hash", Role.CITIZEN, home);

    @Test
    void requestUsesTheAreaChosenByTheCitizen() {
        PickupRequest request = new PickupRequest(citizen, other, WasteType.ORGANIC, TimeSlot.EVENING,
                LocalDate.now(), "House 6, Street 8", 33.55, 73.05);

        assertEquals(other, request.getArea());
        assertEquals(33.55, request.getLatitude(), 1e-9);
    }

    @Test
    void areaIsRequired() {
        assertThrows(IllegalArgumentException.class, () ->
                new PickupRequest(citizen, null, WasteType.ORGANIC, TimeSlot.EVENING,
                        LocalDate.now(), "House 6, Street 8", 33.55, 73.05));
    }
}
