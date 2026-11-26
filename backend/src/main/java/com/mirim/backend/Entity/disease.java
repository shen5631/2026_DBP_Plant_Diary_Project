package com.mirim.backend.Entity;

import jakarta.persistence.*;
import org.springframework.data.repository.cdi.Eager;

@Entity
@Table(name = "disease")
public class disease {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "disease_id", nullable = false)
    private int diseaseId;

    @Column(name = "disease_name", nullable = false)
    private String diseaseName;

    @Column(name = "disease_text", nullable = true)
    private String diseaseText;

    public int getDiseaseId() {
        return diseaseId;
    }

    public void setDiseaseId(int diseaseId) {
        this.diseaseId = diseaseId;
    }

    public String getDiseaseName() {
        return diseaseName;
    }

    public void setDiseaseName(String diseaseName) {
        this.diseaseName = diseaseName;
    }

    public String getDiseaseText() {
        return diseaseText;
    }

    public void setDiseaseText(String diseaseText) {
        this.diseaseText = diseaseText;
    }
}
