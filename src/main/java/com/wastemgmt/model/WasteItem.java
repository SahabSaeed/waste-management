package com.wastemgmt.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** One entry of the waste classification guide (Feature 2). */
@Entity
@Table(name = "waste_items")
public class WasteItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WasteType wasteType;

    @Column(nullable = false)
    private String bin;

    @Column(nullable = false)
    private boolean recyclable;

    @Column(nullable = false)
    private double ratePerKg;

    @Column(length = 255)
    private String tip;

    protected WasteItem() {
        // required by JPA
    }

    public WasteItem(String name, WasteType wasteType, String bin,
                     boolean recyclable, double ratePerKg, String tip) {
        if (ratePerKg < 0) {
            throw new IllegalArgumentException("Rate per kg cannot be negative");
        }
        this.name = name;
        this.wasteType = wasteType;
        this.bin = bin;
        this.recyclable = recyclable;
        this.ratePerKg = ratePerKg;
        this.tip = tip;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public WasteType getWasteType() {
        return wasteType;
    }

    public String getBin() {
        return bin;
    }

    public boolean isRecyclable() {
        return recyclable;
    }

    public double getRatePerKg() {
        return ratePerKg;
    }

    public String getTip() {
        return tip;
    }
}
