package com.wastemgmt.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** A configurable assumption used for the waste-to-energy estimates (Feature 4). */
@Entity
@Table(name = "conversion_factors")
public class ConversionFactor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(nullable = false)
    private String label;

    @Column(nullable = false)
    private double value;

    @Column(nullable = false)
    private String unit;

    @Column(length = 255)
    private String source;

    protected ConversionFactor() {
        // required by JPA
    }

    public ConversionFactor(String name, String label, double value, String unit, String source) {
        this.name = name;
        this.label = label;
        setValue(value);
        this.unit = unit;
        this.source = source;
    }

    public void setValue(double value) {
        if (value <= 0) {
            throw new IllegalArgumentException("A conversion factor must be greater than 0");
        }
        this.value = value;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getLabel() {
        return label;
    }

    public double getValue() {
        return value;
    }

    public String getUnit() {
        return unit;
    }

    public String getSource() {
        return source;
    }
}
