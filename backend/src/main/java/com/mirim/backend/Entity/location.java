package com.mirim.backend.Entity;

import jakarta.persistence.*;

@Entity
@Table(name = "location")
public class location {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "location_id", nullable = false)
    private int locationId;

    @Column(name = "location_name", nullable = false)
    private String locationName;

    @Column(name = "light_location", nullable = false)
    private int lightLocation;

    public int getLocationId() {
        return locationId;
    }

    public void setLocationId(int locationId) {
        this.locationId = locationId;
    }

    public String getLocationName() {
        return locationName;
    }

    public void setLocationName(String locationName) {
        this.locationName = locationName;
    }

    public int getLightLocation() {
        return lightLocation;
    }

    public void setLightLocation(int lightLocation) {
        this.lightLocation = lightLocation;
    }
}
