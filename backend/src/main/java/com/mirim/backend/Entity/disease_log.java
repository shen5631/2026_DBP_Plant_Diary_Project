package com.mirim.backend.Entity;

import jakarta.persistence.*;
import org.springframework.cglib.core.Local;

import java.time.LocalDateTime;

@Entity
@Table(name = "disease_log")
public class disease_log {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "img_id", nullable = false)
    private int imgId;

    @Column(name = "disease_log_id", nullable = false)
    private int diseaseLogId;

    @JoinColumn(name = "plant_id", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY)
    private plant plantId;

    @JoinColumn(name = "disease_id", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY)
    private disease diseaseId;

    @Column(name = "disease_date", nullable = false)
    private LocalDateTime diseaseDate;

    @Column(name = "clear_date", nullable = false)
    private LocalDateTime clearDate;

    public int getImgId() {
        return imgId;
    }

    public void setImgId(int imgId) {
        this.imgId = imgId;
    }

    public int getDiseaseLogId() {
        return diseaseLogId;
    }

    public void setDiseaseLogId(int diseaseLogId) {
        this.diseaseLogId = diseaseLogId;
    }

    public plant getPlantId() {
        return plantId;
    }

    public void setPlantId(plant plantId) {
        this.plantId = plantId;
    }

    public disease getDiseaseId() {
        return diseaseId;
    }

    public void setDiseaseId(disease diseaseId) {
        this.diseaseId = diseaseId;
    }

    public LocalDateTime getDiseaseDate() {
        return diseaseDate;
    }

    public void setDiseaseDate(LocalDateTime diseaseDate) {
        this.diseaseDate = diseaseDate;
    }

    public LocalDateTime getClearDate() {
        return clearDate;
    }

    public void setClearDate(LocalDateTime clearDate) {
        this.clearDate = clearDate;
    }
}
