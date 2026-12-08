package com.wastemgmt.model;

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

/** A place that can use organic waste: biogas plant, compost unit or dairy farm. */
@Entity
@Table(name = "recycling_facilities")
public class RecyclingFacility {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FacilityType type;

    @ManyToOne(optional = false)
    @JoinColumn(name = "area_id")
    private Area area;

    protected RecyclingFacility() {
        // required by JPA
    }

    public RecyclingFacility(String name, FacilityType type, Area area) {
        this.name = name;
        this.type = type;
        this.area = area;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public FacilityType getType() {
        return type;
    }

    public Area getArea() {
        return area;
    }
}
