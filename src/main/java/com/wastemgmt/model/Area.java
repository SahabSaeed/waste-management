package com.wastemgmt.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/** A neighbourhood inside a city. The same area name can exist in different cities. */
@Entity
@Table(name = "area", uniqueConstraints = @UniqueConstraint(columnNames = {"city_id", "name"}))
public class Area {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @ManyToOne(optional = false)
    @JoinColumn(name = "city_id")
    private City city;

    protected Area() {
        // required by JPA
    }

    public Area(City city, String name) {
        this.city = city;
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public City getCity() {
        return city;
    }

    /** For example "Saddar, Rawalpindi". */
    public String getFullName() {
        return name + ", " + city.getName();
    }
}
