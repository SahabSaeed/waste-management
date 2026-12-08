package com.wastemgmt.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TimeSlotTest {

    private final LocalDate today = LocalDate.of(2026, 12, 6);

    private LocalDateTime at(int hour, int minute) {
        return LocalDateTime.of(today, LocalTime.of(hour, minute));
    }

    @Test
    void morningSlotHasEndedInTheEvening() {
        assertTrue(TimeSlot.MORNING.hasEndedOn(today, at(22, 12)));
    }

    @Test
    void morningSlotIsStillOpenAtTenInTheMorning() {
        assertFalse(TimeSlot.MORNING.hasEndedOn(today, at(10, 0)));
    }

    @Test
    void slotEndsExactlyAtItsEndTime() {
        assertTrue(TimeSlot.AFTERNOON.hasEndedOn(today, at(16, 0)));
        assertFalse(TimeSlot.AFTERNOON.hasEndedOn(today, at(15, 59)));
    }

    @Test
    void aFutureDateIsNeverEnded() {
        assertFalse(TimeSlot.MORNING.hasEndedOn(today.plusDays(1), at(22, 12)));
    }
}
