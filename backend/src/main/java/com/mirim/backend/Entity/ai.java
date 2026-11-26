package com.mirim.backend.Entity;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "ai_log")
public class ai {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ai_log_id", nullable = false)
    private int aiLogId;

    @ManyToOne
    @JoinColumn(name = "plant_id", nullable = false)
    private plant plantId;

    @Column(name = "ai_log_date", nullable = false)
    private LocalDate aiLogDate;

    @Column(name = "user_text", nullable = false)
    private String userText;

    @Column(name = "ai_text", nullable = false)
    private String aiText;

    public int getAiLogId() {
        return aiLogId;
    }

    public void setAiLogId(int aiLogId) {
        this.aiLogId = aiLogId;
    }

    public plant getPlantId() {
        return plantId;
    }

    public void setPlantId(plant plantId) {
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
