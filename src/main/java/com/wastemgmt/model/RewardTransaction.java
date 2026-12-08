package com.wastemgmt.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/** One line in a citizen's reward history. */
@Entity
@Table(name = "reward_transactions")
public class RewardTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "pickup_request_id")
    private PickupRequest pickupRequest;

    @Column(nullable = false)
    private int points;

    @Column(nullable = false)
    private String reason;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    protected RewardTransaction() {
        // required by JPA
    }

    public RewardTransaction(User user, PickupRequest pickupRequest, int points, String reason) {
        if (points <= 0) {
            throw new IllegalArgumentException("Points must be positive");
        }
        this.user = user;
        this.pickupRequest = pickupRequest;
        this.points = points;
        this.reason = reason;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public PickupRequest getPickupRequest() {
        return pickupRequest;
    }

    public int getPoints() {
        return points;
    }

    public String getReason() {
        return reason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
