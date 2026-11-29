package com.mirim.backend.service;

import com.mirim.backend.DTO.SpeciesAiResponse_DTO;
import com.mirim.backend.DTO.SpeciesResponse_DTO;
import com.mirim.backend.DTO.ai_lookup_DTO;
import com.mirim.backend.DTO.post_species_DTO;
import com.mirim.backend.exception.api_exception;
import com.mirim.backend.repository.plant_repository;
import com.mirim.backend.repository.species_repository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
public class species_service {

    private static final Logger log = LoggerFactory.getLogger(species_service.class);
    private static final Set<String> SUNLIGHTS = Set.of("양지", "반양지", "음지");
    private static final Set<String> SOURCES = Set.of("HUMAN", "AI");

    private final species_repository species_repository;
    private final plant_repository plant_repository;
    private final gemini_service gemini_service;

    public species_service(species_repository species_repository, plant_repository plant_repository, gemini_service gemini_service) {
        this.species_repository = species_repository;
        this.plant_repository = plant_repository;
        this.gemini_service = gemini_service;
    }

    // 2-1. 식물 종 검색 (keyword가 없으면 전체 목록)
    public List<SpeciesResponse_DTO> get_species(String keyword){
        String kw = keyword == null ? "" : keyword.trim();
        if (kw.length() > 50) throw bad("검색어는 50자 이하로 입력해 주세요.");

        // LIKE 검색에서 % _ 가 특수문자로 동작하지 않도록 이스케이프 (쿼리의 ESCAPE '|' 와 짝)
        String escaped = kw.replace("|", "||").replace("%", "|%").replace("_", "|_");

        return species_repository.select_species(escaped).stream()
                .map(r -> new SpeciesResponse_DTO(
                        r.getSpeciesId(), r.getPlantName(), r.getScientific(),
                        r.getWater(), r.getWaterSize(), r.getSunlight(), r.getSource()))
                .toList();
    }

    // 2-2. AI 식물 정보 조회 (저장하지 않는다)
    public SpeciesAiResponse_DTO lookup_ai(ai_lookup_DTO req){
        if (req == null || req.plantName() == null || req.plantName().isBlank()) throw bad("식물 이름을 입력해 주세요.");
        String name = req.plantName().trim();
        if (name.length() > 50) throw bad("식물 이름은 50자 이하로 입력해 주세요.");

        gemini_service.Result r = gemini_service.lookup_species(name);

        // AI가 모르는 식물이거나 값이 규칙에 어긋나면 400 (프론트는 "AI도 찾지 못했어요" 화면을 보여준다)
        String notFound = "AI도 찾지 못했어요. 이름을 다시 확인하거나 직접 입력해 주세요.";
        if (!r.found()) throw rejected(name, "AI가 모르는 식물(found=false)", notFound);
        if (r.water() == null || r.water() < 1 || r.water() > 60)
            throw rejected(name, "물 주기 범위 밖: " + r.water(), notFound);
        if (r.waterSize() == null || r.waterSize() < 1)
            throw rejected(name, "물 양 이상: " + r.waterSize(), notFound);
        if (r.sunlight() == null || !SUNLIGHTS.contains(r.sunlight()))
            throw rejected(name, "햇빛 값 이상: " + r.sunlight(), notFound);

        String scientific = r.scientific() == null || r.scientific().isBlank() ? null : r.scientific().trim();
        if (scientific != null && scientific.length() > 100) scientific = scientific.substring(0, 100);

        return new SpeciesAiResponse_DTO(name, scientific, r.water(), r.waterSize(), r.sunlight(), "AI");
    }

    @Transactional
    public int insert_species(post_species_DTO speciesDto){
        if (speciesDto.plantName() == null || speciesDto.plantName().isBlank()) throw bad("식물 이름을 입력해 주세요.");
        String name = speciesDto.plantName().trim();
        if (name.length() > 50) throw bad("식물 이름은 50자 이하로 입력해 주세요.");

        String scientific = speciesDto.scientific() == null || speciesDto.scientific().isBlank()
                ? null : speciesDto.scientific().trim();
        if (scientific != null && scientific.length() > 100) throw bad("학명은 100자 이하로 입력해 주세요.");

        if (speciesDto.water() == null || speciesDto.water() < 1 || speciesDto.water() > 60)
            throw bad("물 주기는 1~60일로 입력해 주세요.");
        if (speciesDto.waterSize() == null || speciesDto.waterSize() < 1)
            throw bad("물 양은 1ml 이상으로 입력해 주세요.");
        if (speciesDto.sunlight() == null || !SUNLIGHTS.contains(speciesDto.sunlight()))
            throw bad("최소 햇빛량은 양지, 반양지, 음지 중 하나여야 해요.");
        if (speciesDto.source() == null || !SOURCES.contains(speciesDto.source()))
            throw bad("등록 방식은 HUMAN 또는 AI여야 해요.");

        // 이름 중복은 DB의 UNIQUE(uq_species_name)가 막고, global_exception_handler가 409 메시지로 바꿔준다
        post_species_DTO cleaned = new post_species_DTO(
                name, scientific, speciesDto.water(), speciesDto.waterSize(),
                speciesDto.sunlight(), speciesDto.source());
        species_repository.insert_species(cleaned);

        return plant_repository.select_last_insert_id();
    }

    // 사용자에게는 같은 메시지를 보여주고, 어떤 규칙에 걸렸는지는 서버 로그에만 남긴다
    private api_exception rejected(String name, String reason, String message) {
        log.info("AI 조회 거절: 이름={}, 사유={}", name, reason);
        return bad(message);
    }

    private api_exception bad(String message) {
        return new api_exception(HttpStatus.BAD_REQUEST, message);
    }
}
