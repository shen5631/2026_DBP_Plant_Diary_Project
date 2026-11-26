package com.mirim.backend.Entity;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "ai_log")
public class ai {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ai_log_id", nullable = false)
    private int aiLogId;

    // FK는 쿼리로 직접 JOIN 하므로 객체 연결(@ManyToOne) 대신 숫자 컬럼으로 둔다
    @Column(name = "plant_id", nullable = false)
    private int plantId;

    @Column(name = "ai_log_date", nullable = false)
    private LocalDate aiLogDate;

    @Column(name = "user_text", nullable = false, columnDefinition = "TEXT")
    private String userText;

    @Column(name = "ai_text", nullable = true, columnDefinition = "TEXT")
    private String aiText;

    public int getAiLogId() {
        return aiLogId;
    }

    public void setAiLogId(int aiLogId) {
        this.aiLogId = aiLogId;
    }

    public int getPlantId() {
        return plantId;
    }

    public void setPlantId(int plantId) {
        this.plantId = plantId;
    }

    public LocalDate getAiLogDate() {
        return aiLogDate;
    }

    public void setAiLogDate(LocalDate aiLogDate) {
        this.aiLogDate = aiLogDate;
    }

    public String getUserText() {
        return userText;
    }

    public void setUserText(String userText) {
        this.userText = userText;
    }

    public String getAiText() {
        return aiText;
    }

    public void setAiText(String aiText) {
        this.aiText = aiText;
    }
}
