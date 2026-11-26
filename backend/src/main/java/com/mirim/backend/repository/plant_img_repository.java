package com.mirim.backend.repository;

import com.mirim.backend.DTO.PlantImgRow_DTO;
import com.mirim.backend.Entity.plant_img;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface plant_img_repository extends JpaRepository<plant_img,Integer> {


    @Query(value = """
            SELECT img_id   AS imgId,
                   img_name AS imgName,
                   img_day  AS imgDay,
                   img_path AS imgPath
            FROM plant_img
            ORDER BY img_day
            """, nativeQuery = true)
    List<PlantImgRow_DTO> select_all_img();
}
