package com.mirim.backend.Entity;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "disease_log")
public class disease_log {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "disease_log_id", nullable = false)
    private int diseaseLogId;

    // FK는 쿼리로 직접 JOIN 하므로 객체 연결(@ManyToOne) 대신 숫자 컬럼으로 둔다
    @Column(name = "plant_id", nullable = false)
    private int plantId;

    @Column(name = "disease_id", nullable = false)
    private int diseaseId;

    @Column(name = "disease_date", nullable = false)
    private LocalDate diseaseDate;

    // NULL이면 아직 해결되지 않은(진행 중인) 질병
    @Column(name = "clear_date", nullable = true)
    private LocalDate clearDate;

    public int getDiseaseLogId() {
        return diseaseLogId;
    }

    public void setDiseaseLogId(int diseaseLogId) {
        this.diseaseLogId = diseaseLogId;
    }

    public int getPlantId() {
        return plantId;
    }

    public void setPlantId(int plantId) {
        this.plantId = plantId;
    }

    public int getDiseaseId() {
        return diseaseId;
    }

    public void setDiseaseId(int diseaseId) {
        this.diseaseId = diseaseId;
    }

    public LocalDate getDiseaseDate() {
        return diseaseDate;
    }

    public void setDiseaseDate(LocalDate diseaseDate) {
        this.diseaseDate = diseaseDate;
    }

    public LocalDate getClearDate() {
        return clearDate;
    }

    public void setClearDate(LocalDate clearDate) {
        this.clearDate = clearDate;
    }
}
