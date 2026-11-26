package com.mirim.backend.Entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Fetch;

import javax.annotation.processing.Generated;
import java.time.LocalDateTime;

@Entity
@Table(name = "my_plant")
public class plant {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        @Column(name = "plant_id", nullable = false)
        private int plantId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "species_id", nullable = false)
    private species species;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_Id", nullable = false)
    private location locationId;

    @Column(name = "area", nullable = false)
    private String area;

    @Column(name = "nickname", nullable = false)
    private String nickname;

    @Column(name = "start_date", nullable = false)
    private LocalDateTime start_date;

    @Column(name = "memo", nullable = true)
    private String memo;

    public int getPlantId() {
        return plantId;
    }

    public void setPlantId(int plantId) {
        this.plantId = plantId;
    }

    public species getSpecies() {
        return species;
    }

    public void setSpecies(species species) {
        this.species = species;
    }

    public location getLocationId() {
        return locationId;
    }

    public void setLocationId(location locationId) {
        this.locationId = locationId;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public LocalDateTime getStart_date() {
        return start_date;
    }

    public void setStart_date(LocalDateTime start_date) {
        this.start_date = start_date;
    }

    public String getMemo() {
        return memo;
    }

    public void setMemo(String memo) {
        this.memo = memo;
    }





}
