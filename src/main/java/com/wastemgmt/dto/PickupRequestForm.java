package com.wastemgmt.dto;

import com.wastemgmt.model.TimeSlot;
import com.wastemgmt.model.WasteType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class PickupRequestForm {

    @NotNull(message = "Please choose a waste type")
    private WasteType wasteType;

    @NotNull(message = "Please choose a time slot")
    private TimeSlot timeSlot;

    @NotNull(message = "Please choose the pickup area")
    private Long areaId;

    @NotNull(message = "Please choose a pickup date")
    @FutureOrPresent(message = "Pickup date cannot be in the past")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate scheduledDate;

    @NotBlank(message = "House / street details are required")
    @Size(max = 255, message = "Address is too long")
    private String address;

    // Rough bounding box of Pakistan, so a pin dropped far outside the country is rejected.
    @NotNull(message = "Please mark the pickup location on the map")
    @DecimalMin(value = "23.0", message = "The pickup location must be inside Pakistan")
    @DecimalMax(value = "37.5", message = "The pickup location must be inside Pakistan")
    private Double latitude;

    @NotNull(message = "Please mark the pickup location on the map")
    @DecimalMin(value = "60.5", message = "The pickup location must be inside Pakistan")
    @DecimalMax(value = "78.0", message = "The pickup location must be inside Pakistan")
    private Double longitude;

    public WasteType getWasteType() {
        return wasteType;
    }

    public void setWasteType(WasteType wasteType) {
        this.wasteType = wasteType;
    }

    public Long getAreaId() {
        return areaId;
    }

    public void setAreaId(Long areaId) {
        this.areaId = areaId;
    }

    public TimeSlot getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(TimeSlot timeSlot) {
        this.timeSlot = timeSlot;
    }

    public LocalDate getScheduledDate() {
        return scheduledDate;
    }

    public void setScheduledDate(LocalDate scheduledDate) {
        this.scheduledDate = scheduledDate;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }
}
