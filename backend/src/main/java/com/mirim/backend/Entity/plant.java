package com.mirim.backend.Entity;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "my_plant")
public class plant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "plant_id", nullable = false)
    private int plantId;

    // FK는 쿼리로 직접 JOIN 하므로 객체 연결(@ManyToOne) 대신 숫자 컬럼으로 둔다
    @Column(name = "species_id", nullable = false)
    private int speciesId;

    @Column(name = "location_id", nullable = false)
    private int locationId;

    @Column(name = "area", nullable = false)
    private String area;

    @Column(name = "nickname", nullable = false)
    private String nickname;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "memo", nullable = true)
    private String memo;

    public int getPlantId() {
        return plantId;
    }

    public void setPlantId(int plantId) {
        this.plantId = plantId;
    }

    public int getSpeciesId() {
        return speciesId;
    }

    public void setSpeciesId(int speciesId) {
        this.speciesId = speciesId;
    }

    public int getLocationId() {
        return locationId;
    }

    public void setLocationId(int locationId) {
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

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public String getMemo() {
        return memo;
    }

    public void setMemo(String memo) {
        this.memo = memo;
    }
}
