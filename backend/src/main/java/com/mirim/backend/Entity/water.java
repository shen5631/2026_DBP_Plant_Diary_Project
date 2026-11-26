package com.mirim.backend.Entity;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "water_log")
public class water {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "log_id", nullable = false)
    private int logId;

    @JoinColumn(name = "plant_id", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY)
    private plant plantId;

    @Column(name = "water_date", nullable = false)
    private LocalDate waterDate;

    @Column(name = "water_ml", nullable = false)
    private int waterMl;

    public int getLogId() {
        return logId;
    }

    public void setLogId(int logId) {
        this.logId = logId;
    }

    public plant getPlantId() {
        return plantId;
    }

    public void setPlantId(plant plantId) {
        this.plantId = plantId;
    }

    public LocalDate getWaterDate() {
        return waterDate;
    }

    public void setWaterDate(LocalDate waterDate) {
        this.waterDate = waterDate;
    }

    public int getWaterMl() {
        return waterMl;
    }

    public void setWaterMl(int waterMl) {
        this.waterMl = waterMl;
    }
}
