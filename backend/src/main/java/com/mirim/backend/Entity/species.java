package com.mirim.backend.Entity;

import jakarta.persistence.*;

@Entity
@Table(name = "plant_species")
public class species {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "species_id", nullable = false)
    private int speciesId;

    @Column(name = "plant_name", nullable = false)
    private String plantName;

    @Column(name = "scientific", nullable = true)
    private String scientific;

    @Column(name = "water", nullable = false)
    private int water;

    @Column(name = "water_size", nullable = false)
    private int waterSize;

    @Column(name = "sunlight", nullable = false)
    private String sunlight;

    @Column(name = "source", nullable = false)
    private String source;

    public int getSpeciesId() {
        return speciesId;
    }

    public void setSpeciesId(int speciesId) {
        this.speciesId = speciesId;
    }

    public String getPlantName() {
        return plantName;
    }

    public void setPlantName(String plantName) {
        this.plantName = plantName;
    }

    public String getScientific() {
        return scientific;
    }

    public void setScientific(String scientific) {
        this.scientific = scientific;
    }

    public int getWater() {
        return water;
    }

    public void setWater(int water) {
        this.water = water;
    }

    public int getWaterSize() {
        return waterSize;
    }

    public void setWaterSize(int waterSize) {
        this.waterSize = waterSize;
    }

    public String getSunlight() {
        return sunlight;
    }

    public void setSunlight(String sunlight) {
        this.sunlight = sunlight;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }
}
