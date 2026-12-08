package com.wastemgmt.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public enum TimeSlot {
    MORNING("Morning (8am - 12pm)", LocalTime.of(12, 0)),
    AFTERNOON("Afternoon (12pm - 4pm)", LocalTime.of(16, 0)),
    EVENING("Evening (4pm - 8pm)", LocalTime.of(20, 0));

    private final String displayName;
    private final LocalTime endTime;

    TimeSlot(String displayName, LocalTime endTime) {
        this.displayName = displayName;
        this.endTime = endTime;
    }

    public String getDisplayName() {
        return displayName;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    /** True if this slot has already finished on the given date (only possible for today). */
    public boolean hasEndedOn(LocalDate date, LocalDateTime now) {
        return date.equals(now.toLocalDate()) && !now.toLocalTime().isBefore(endTime);
    }
}
