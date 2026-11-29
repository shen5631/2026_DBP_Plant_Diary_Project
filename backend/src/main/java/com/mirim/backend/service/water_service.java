package com.mirim.backend.service;

import com.mirim.backend.DTO.WaterInfoRow_DTO;
import com.mirim.backend.DTO.WaterPostResponse_DTO;
import com.mirim.backend.DTO.WaterResponse_DTO;
import com.mirim.backend.DTO.post_water_DTO;
import com.mirim.backend.exception.api_exception;
import com.mirim.backend.repository.plant_repository;
import com.mirim.backend.repository.water_repository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class water_service {

    private static final int MAX_LIMIT = 100000;

    private final water_repository water_repository;
    private final plant_repository plant_repository;

    public water_service(water_repository water_repository, plant_repository plant_repository) {
        this.water_repository = water_repository;
        this.plant_repository = plant_repository;
    }

    // 4-1. 물주기 기록 (+ 과습 경고)
    @Transactional
    public WaterPostResponse_DTO post_water(int plantId, post_water_DTO req){
        if (req == null || req.waterDate() == null) throw bad("물준 날짜를 입력해 주세요.");
        if (req.waterMl() == null || req.waterMl() < 1) throw bad("물 양은 1ml 이상으로 입력해 주세요.");
        if (req.waterDate().isAfter(LocalDate.now())) throw bad("물준 날짜는 오늘 이후일 수 없어요.");

        WaterInfoRow_DTO info = water_repository.select_water_info(plantId)
                .orElseThrow(() -> new api_exception(HttpStatus.NOT_FOUND, "식물을 찾을 수 없습니다."));

        LocalDate startDate = LocalDate.parse(info.getStartDate());
        if (req.waterDate().isBefore(startDate))
            throw bad("키우기 시작한 날(" + startDate + ")보다 이전에는 물을 줄 수 없어요.");

        // 과습 경고 판단 (기록은 항상 저장한다)
        boolean tooOften = false;
        String last = water_repository.select_last_water_date(plantId, req.waterDate());
        if (last != null) {
            long gap = ChronoUnit.DAYS.between(LocalDate.parse(last), req.waterDate());
            tooOften = gap * 2 < info.getWater();                       // 간격 < 물 주기의 절반
        }
        boolean tooMuch = (long) req.waterMl() * 2 > (long) info.getWaterSize() * 3;   // 물 양 > 종의 물 양 × 1.5

        water_repository.insert_water(plantId, req);
        Integer logId = plant_repository.select_last_insert_id();

        String message = null;
        if (tooOften && tooMuch) message = "물을 너무 자주, 너무 많이 줬어요. 뿌리가 썩을 수 있어요.";
        else if (tooOften)       message = "물을 너무 자주 줬어요. 뿌리가 썩을 수 있어요.";
        else if (tooMuch)        message = "물을 너무 많이 줬어요. 뿌리가 썩을 수 있어요.";

        return new WaterPostResponse_DTO(logId, message != null, message);
    }

    // 4-2. 물주기 이력 (limit이 없으면 전체)
    public List<WaterResponse_DTO> get_water_list(int plantId, Integer limit){
        if (limit != null && limit < 1) throw bad("limit은 1 이상이어야 해요.");
        int size = limit == null ? MAX_LIMIT : Math.min(limit, MAX_LIMIT);

        // 식물이 없으면 빈 배열이 아니라 404로 알려준다
        water_repository.select_water_info(plantId)
                .orElseThrow(() -> new api_exception(HttpStatus.NOT_FOUND, "식물을 찾을 수 없습니다."));

        return water_repository.select_water_list(plantId, size).stream()
                .map(r -> new WaterResponse_DTO(r.getLogId(), r.getWaterDate(), r.getWaterMl()))
                .toList();
    }

    private api_exception bad(String message) {
        return new api_exception(HttpStatus.BAD_REQUEST, message);
    }
}
