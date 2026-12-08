package com.wastemgmt.model;

import com.wastemgmt.exception.InvalidStatusTransitionException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "pickup_requests")
public class PickupRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "citizen_id")
    private User citizen;

    @ManyToOne(optional = false)
    @JoinColumn(name = "area_id")
    private Area area;

    @ManyToOne
    @JoinColumn(name = "collector_id")
    private User assignedCollector;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WasteType wasteType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TimeSlot timeSlot;

    @Column(nullable = false)
    private LocalDate scheduledDate;

    @Column(nullable = false)
    private String address;

    private Double latitude;

    private Double longitude;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PickupStatus status;

    private Double weightKg;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private LocalDateTime completedAt;

    /** Optimistic lock: if two collectors accept at the same moment, the second save fails. */
    @Version
    private long version;

    protected PickupRequest() {
        // required by JPA
    }

    public PickupRequest(User citizen, WasteType wasteType, TimeSlot timeSlot,
                         LocalDate scheduledDate, String address) {
        if (citizen.getArea() == null) {
            throw new IllegalArgumentException("Citizen must belong to an area");
        }
        this.citizen = citizen;
        this.area = citizen.getArea();
        this.wasteType = wasteType;
        this.timeSlot = timeSlot;
        this.scheduledDate = scheduledDate;
        this.address = address;
        this.status = PickupStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    public PickupRequest(User citizen, WasteType wasteType, TimeSlot timeSlot,
                         LocalDate scheduledDate, String address, double latitude, double longitude) {
        this(citizen, wasteType, timeSlot, scheduledDate, address);
        if (latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("Location is outside valid latitude/longitude range");
        }
        this.latitude = latitude;
        this.longitude = longitude;
    }

    /** Request for a specific area (the citizen picks it inside their own city). */
    public PickupRequest(User citizen, Area area, WasteType wasteType, TimeSlot timeSlot,
                         LocalDate scheduledDate, String address, double latitude, double longitude) {
        this(citizen, wasteType, timeSlot, scheduledDate, address, latitude, longitude);
        if (area == null) {
            throw new IllegalArgumentException("Pickup area is required");
        }
        this.area = area;
    }

    // ---- behaviour: the only ways the state of a request can change ----

    /**
     * Records which collector the system suggests. Every collector of the area can still accept the
     * request; the first one to accept becomes its collector.
     */
    public void suggestCollector(User collector) {
        if (status != PickupStatus.PENDING) {
            throw new IllegalStateException("Only a pending request can get a suggested collector");
        }
        this.assignedCollector = collector;
    }

    public void accept(User collector) {
        requireTransitionTo(PickupStatus.ACCEPTED);
        this.assignedCollector = collector;
        assert assignedCollector != null : "An accepted request must have a collector";
        this.status = PickupStatus.ACCEPTED;
    }

    public void markCollected(double weightKg) {
        if (weightKg <= 0) {
            throw new IllegalArgumentException("Weight must be greater than 0");
        }
        if (scheduledDate.isAfter(LocalDate.now())) {
            throw new IllegalStateException("This pickup is scheduled for " + scheduledDate
                    + " and cannot be marked as collected before that date");
        }
        requireTransitionTo(PickupStatus.COLLECTED);
        this.weightKg = weightKg;
        this.completedAt = LocalDateTime.now();
        this.status = PickupStatus.COLLECTED;
    }

    private void requireTransitionTo(PickupStatus next) {
        if (!status.canTransitionTo(next)) {
            throw new InvalidStatusTransitionException(status, next);
        }
    }

    // ---- getters only (no setters, so outside code cannot bypass the rules) ----

    public Long getId() {
        return id;
    }

    public User getCitizen() {
        return citizen;
    }

    public Area getArea() {
        return area;
    }

    public User getAssignedCollector() {
        return assignedCollector;
    }

    public WasteType getWasteType() {
        return wasteType;
    }

    public TimeSlot getTimeSlot() {
        return timeSlot;
    }

    public LocalDate getScheduledDate() {
        return scheduledDate;
    }

    public String getAddress() {
        return address;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public PickupStatus getStatus() {
        return status;
    }

    public Double getWeightKg() {
        return weightKg;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }
}
