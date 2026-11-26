package com.mirim.backend.Entity;

import jakarta.persistence.*;

@Entity
@Table(name = "plant_img")
public class plant_img {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "img_id", nullable = false)
    private int imgId;

    @Column(name = "img_name", nullable = false)
    private String imgName;

    @Column(name = "img_day", nullable = false)
    private int imgDay;

    @Column(name = "img_path", nullable = false)
    private String imgPath;

    public int getImgId() {
        return imgId;
    }

    public void setImgId(int imgId) {
        this.imgId = imgId;
    }

    public String getImgName() {
        return imgName;
    }

    public void setImgName(String imgName) {
        this.imgName = imgName;
    }

    public int getImgDay() {
        return imgDay;
    }

    public void setImgDay(int imgDay) {
        this.imgDay = imgDay;
    }

    public String getImgPath() {
        return imgPath;
    }

    public void setImgPath(String imgPath) {
        this.imgPath = imgPath;
    }
}
