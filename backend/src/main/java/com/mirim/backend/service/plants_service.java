package com.mirim.backend.service;

import com.mirim.backend.DTO.PlantDetailResponse_DTO;
import com.mirim.backend.DTO.PlantDetailRow_DTO;
import com.mirim.backend.DTO.PlantGrowthResponse_DTO;
import com.mirim.backend.DTO.PlantImgRow_DTO;
import com.mirim.backend.DTO.PlantListResponse_DTO;
import com.mirim.backend.DTO.post_plant_DTO;
import com.mirim.backend.exception.api_exception;
import com.mirim.backend.repository.plant_img_repository;
import com.mirim.backend.repository.plant_repository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class plants_service {

    private final plant_repository plant_repository;
    private final plant_img_repository plant_img_repository;

    public plants_service(plant_repository plant_repository, plant_img_repository plant_img_repository) {
        this.plant_repository = plant_repository;
        this.plant_img_repository = plant_img_repository;
    }

    public List<PlantListResponse_DTO> get_plant(){
        return plant_repository.select_plant().stream()
                .map(r -> new PlantListResponse_DTO(
                        r.getPlantId(),
                        r.getNickname(),
                        r.getSpeciesName(),
                        r.getLocationName(),
                        r.getArea(),
                        r.getDaysGrown(),
                        r.getImgName(),
                        r.getImgPath(),
                        r.getDaysToNextStage(),
                        r.getNextWaterDate(),
                        r.getDday(),
                        r.getDday() != null && r.getDday() <= 0   // 다음 물주기일이 오늘이거나 지났으면 목마름
                ))
                .toList();
    }

    public PlantDetailResponse_DTO get_plant_detail(int plantId){
        PlantDetailRow_DTO r = plant_repository.select_plant_detail(plantId)
                .orElseThrow(() -> new api_exception(HttpStatus.NOT_FOUND, "식물을 찾을 수 없습니다."));

        return new PlantDetailResponse_DTO(
                r.getPlantId(),
                r.getNickname(),
                r.getArea(),
                r.getStartDate(),
                r.getMemo(),
                new PlantDetailResponse_DTO.Species(
                        r.getSpeciesId(), r.getPlantName(), r.getScientific(),
                        r.getWater(), r.getWaterSize(), r.getSunlight(), r.getSource()),
                new PlantDetailResponse_DTO.Location(
                        r.getLocationId(), r.getLocationName(), r.getLightLocation()),
                r.getDaysGrown(),
                r.getImgName(),
                r.getImgPath()
        );
    }

    @Transactional
    public int post_plant(post_plant_DTO plantDto){
        if (plantDto.speciesId() == null) throw bad("speciesId를 입력해 주세요.");
        if (plantDto.locationId() == null) throw bad("locationId를 입력해 주세요.");
        if (plantDto.area() == null || plantDto.area().isBlank()) throw bad("지역을 입력해 주세요.");
        if (plantDto.area().trim().length() > 100) throw bad("지역은 100자 이하로 입력해 주세요.");
        if (plantDto.nickname() == null || plantDto.nickname().isBlank()) throw bad("닉네임을 입력해 주세요.");
        if (plantDto.nickname().trim().length() > 50) throw bad("닉네임은 50자 이하로 입력해 주세요.");
        if (plantDto.startDate() == null) throw bad("키우기 시작한 날짜를 입력해 주세요.");
        if (plantDto.startDate().isAfter(LocalDate.now())) throw bad("키우기 시작한 날짜는 오늘 이후일 수 없어요.");

        // 종/위치가 없거나(FK) 닉네임이 중복(UNIQUE)이면 DB가 막고, global_exception_handler가 메시지로 바꿔준다
        String nickname = plantDto.nickname().trim();

        post_plant_DTO cleaned = new post_plant_DTO(
                plantDto.speciesId(),
                plantDto.locationId(),
                plantDto.area().trim(),
                nickname,
                plantDto.startDate(),
                plantDto.memo() == null || plantDto.memo().isBlank() ? null : plantDto.memo().trim()
        );
        plant_repository.insert_plant(cleaned);

        return plant_repository.select_last_insert_id();
    }

    @Transactional
    public void delete_plant(int plantId){
        if (plant_repository.delete_plant(plantId) == 0)
            throw new api_exception(HttpStatus.NOT_FOUND, "식물을 찾을 수 없습니다.");
    }

    public PlantGrowthResponse_DTO get_plant_growth(int plantId){
        int daysGrown = plant_repository.select_plant_detail(plantId)
                .orElseThrow(() -> new api_exception(HttpStatus.NOT_FOUND, "식물을 찾을 수 없습니다."))
                .getDaysGrown();

        List<PlantImgRow_DTO> rows = plant_img_repository.select_all_img();   // img_day 오름차순

        List<PlantGrowthResponse_DTO.Stage> stages = new ArrayList<>();
        PlantGrowthResponse_DTO.Stage current = null;
        Integer daysToNextStage = null;

        for (PlantImgRow_DTO row : rows) {
            boolean reached = row.getImgDay() <= daysGrown;   // 시작 일차에 도달했는가
            PlantGrowthResponse_DTO.Stage stage = new PlantGrowthResponse_DTO.Stage(
                    row.getImgId(), row.getImgName(), row.getImgDay(), row.getImgPath(), reached);
            stages.add(stage);

            if (reached) {
                current = stage;                                // 도달한 단계 중 마지막이 현재 단계
            } else if (daysToNextStage == null) {
                daysToNextStage = row.getImgDay() - daysGrown;  // 처음 만나는 미도달 단계가 다음 단계
            }
        }

        return new PlantGrowthResponse_DTO(daysGrown, current, daysToNextStage, stages);
    }

    private api_exception bad(String message) {
        return new api_exception(HttpStatus.BAD_REQUEST, message);
    }
}
