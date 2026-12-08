package com.wastemgmt.model;

import com.wastemgmt.exception.InvalidReportTransitionException;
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

import java.time.LocalDateTime;

@Entity
@Table(name = "dumping_reports")
public class DumpingReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "reporter_id")
    private User reporter;

    @ManyToOne(optional = false)
    @JoinColumn(name = "area_id")
    private Area area;

    @Column(nullable = false)
    private double latitude;

    @Column(nullable = false)
    private double longitude;

    @Column(nullable = false, length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReportStatus status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    protected DumpingReport() {
        // required by JPA
    }

    public DumpingReport(User reporter, double latitude, double longitude, String description) {
        if (reporter.getArea() == null) {
            throw new IllegalArgumentException("Reporter must belong to an area");
        }
        if (latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("Location is outside valid latitude/longitude range");
        }
        this.reporter = reporter;
        this.area = reporter.getArea();
        this.latitude = latitude;
        this.longitude = longitude;
        this.description = description;
        this.status = ReportStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    public void verify() {
        moveTo(ReportStatus.VERIFIED);
    }

    public void resolve() {
        moveTo(ReportStatus.RESOLVED);
    }

    public void reject() {
        moveTo(ReportStatus.REJECTED);
    }

    private void moveTo(ReportStatus next) {
        if (!status.canTransitionTo(next)) {
            throw new InvalidReportTransitionException(status, next);
        }
        this.status = next;
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public User getReporter() {
        return reporter;
    }

    public Area getArea() {
        return area;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public String getDescription() {
        return description;
    }

    public ReportStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
