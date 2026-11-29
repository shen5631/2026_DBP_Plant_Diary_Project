package com.mirim.backend.service;

import com.mirim.backend.DTO.AiLogResponse_DTO;
import com.mirim.backend.DTO.PlantDetailRow_DTO;
import com.mirim.backend.DTO.DiseaseLogRow_DTO;
import com.mirim.backend.DTO.WaterRow_DTO;
import com.mirim.backend.DTO.post_ai_DTO;
import com.mirim.backend.exception.api_exception;
import com.mirim.backend.repository.ai_repository;
import com.mirim.backend.repository.disease_log_repository;
import com.mirim.backend.repository.plant_repository;
import com.mirim.backend.repository.water_repository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class ai_service {

    private static final int MAX_USER_TEXT = 1000;
    private static final int MAX_AI_TEXT = 5000;
    private static final int RECENT_COUNT = 10;     // AI에게 보낼 최근 기록 개수

    private final ai_repository ai_repository;
    private final plant_repository plant_repository;
    private final water_repository water_repository;
    private final disease_log_repository disease_log_repository;
    private final gemini_service gemini_service;
    private final TransactionTemplate transaction;

    public ai_service(ai_repository ai_repository,
                      plant_repository plant_repository,
                      water_repository water_repository,
                      disease_log_repository disease_log_repository,
                      gemini_service gemini_service,
                      TransactionTemplate transaction) {
        this.ai_repository = ai_repository;
        this.plant_repository = plant_repository;
        this.water_repository = water_repository;
        this.disease_log_repository = disease_log_repository;
        this.gemini_service = gemini_service;
        this.transaction = transaction;
    }

    // AI 호출(몇 초 걸림) 동안 DB 트랜잭션을 잡고 있지 않도록, 호출은 트랜잭션 밖에서 하고 저장만 트랜잭션으로 묶는다
    public AiLogResponse_DTO post_ai_diagnosis(int plantId, post_ai_DTO req){
        if (req == null || req.userText() == null || req.userText().isBlank()) throw bad("증상을 설명해 주세요.");
        String userText = req.userText().trim();
        if (userText.length() > MAX_USER_TEXT) throw bad("증상 설명은 " + MAX_USER_TEXT + "자 이하로 입력해 주세요.");

        PlantDetailRow_DTO plant = plant_repository.select_plant_detail(plantId)
                .orElseThrow(() -> new api_exception(HttpStatus.NOT_FOUND, "식물을 찾을 수 없습니다."));

        // 식물 종 정보, 위치, 최근 물주기, 질병 기록, 사용자 설명을 모아서 AI에게 보낸다
        LocalDate today = LocalDate.now();
        List<WaterRow_DTO> waters = water_repository.select_water_list(plantId, RECENT_COUNT);
        List<DiseaseLogRow_DTO> diseases = disease_log_repository.select_disease_log_list(plantId);
        String prompt = build_prompt(plant, waters, diseases, userText, today);

        String aiText = gemini_service.diagnose(prompt);          // 실패하면 502, 이 경우 저장하지 않는다
        if (aiText.length() > MAX_AI_TEXT) aiText = aiText.substring(0, MAX_AI_TEXT);

        // 성공했을 때만 ai_log에 저장
        String savedText = aiText;
        Integer aiLogId = transaction.execute(status -> {
            ai_repository.insert_ai_log(plantId, today, userText, savedText);
            return plant_repository.select_last_insert_id();
        });

        return new AiLogResponse_DTO(aiLogId, today.toString(), userText, aiText);
    }

    public List<AiLogResponse_DTO> get_ai_log_list(int plantId){
        // 식물이 없으면 빈 배열이 아니라 404로 알려준다
        if (ai_repository.count_plant(plantId) == 0)
            throw new api_exception(HttpStatus.NOT_FOUND, "식물을 찾을 수 없습니다.");

        return ai_repository.select_ai_log_list(plantId).stream()
                .map(r -> new AiLogResponse_DTO(r.getAiLogId(), r.getAiLogDate(), r.getUserText(), r.getAiText()))
                .toList();
    }

    // AI에게 보낼 글: 식물 정보 + 관리 기록 + 사용자 설명
    private String build_prompt(PlantDetailRow_DTO p, List<WaterRow_DTO> waters, List<DiseaseLogRow_DTO> diseases,
                                String userText, LocalDate today) {
        StringBuilder sb = new StringBuilder();
        sb.append("오늘 날짜: ").append(today).append("\n\n");

        sb.append("[식물 정보]\n");
        sb.append("- 이름: ").append(p.getNickname()).append(" (종: ").append(p.getPlantName());
        if (p.getScientific() != null) sb.append(", 학명: ").append(p.getScientific());
        sb.append(")\n");
        sb.append("- 키운 지: ").append(p.getDaysGrown()).append("일째 (시작일 ").append(p.getStartDate()).append(")\n");
        sb.append("- 이 종의 권장 물 주기: ").append(p.getWater()).append("일마다, 1회 ").append(p.getWaterSize()).append("ml\n");
        sb.append("- 이 종의 최소 햇빛량: ").append(p.getSunlight()).append("\n");
        sb.append("- 두는 곳: ").append(p.getLocationName()).append(" (햇빛 ").append(p.getLightLocation()).append(")\n");
        sb.append("- 지역: ").append(p.getArea()).append("\n");
        if (p.getMemo() != null && !p.getMemo().isBlank()) sb.append("- 사용자 메모: ").append(one_line(p.getMemo())).append("\n");

        sb.append("\n[최근 물주기 기록] (최신순)\n");
        if (waters.isEmpty()) {
            sb.append("- 기록 없음\n");
        } else {
            LocalDate last = LocalDate.parse(waters.get(0).getWaterDate());
            sb.append("- 마지막으로 물 준 지 ").append(ChronoUnit.DAYS.between(last, today)).append("일 지남\n");
            for (int i = 0; i < waters.size(); i++) {
                WaterRow_DTO w = waters.get(i);
                sb.append("- ").append(w.getWaterDate()).append(": ").append(w.getWaterMl()).append("ml");
                if (i + 1 < waters.size()) {     // 다음 줄이 직전 물주기
                    long gap = ChronoUnit.DAYS.between(LocalDate.parse(waters.get(i + 1).getWaterDate()), LocalDate.parse(w.getWaterDate()));
                    sb.append(" (직전 물주기와 ").append(gap).append("일 간격)");
                }
                sb.append("\n");
            }
        }

        sb.append("\n[질병 기록]\n");
        if (diseases.isEmpty()) {
            sb.append("- 기록 없음\n");
        } else {
            for (DiseaseLogRow_DTO d : diseases.stream().limit(RECENT_COUNT).toList()) {
                sb.append("- ").append(d.getDiseaseName()).append(": ").append(d.getDiseaseDate()).append(" 발생, ")
                        .append(d.getClearDate() == null ? "진행 중" : d.getClearDate() + " 해결").append("\n");
            }
        }

        // 사용자 설명은 구분선 안에 넣고, 안에 같은 구분선이 있으면 바꿔서 지시문이 섞이지 않게 한다
        sb.append("\n[사용자 설명]\n\"\"\"\n").append(userText.replace("\"\"\"", "\"")).append("\n\"\"\"\n");
        return sb.toString();
    }

    private String one_line(String s) {
        return s.replaceAll("\\s+", " ").trim();
    }

    private api_exception bad(String message) {
        return new api_exception(HttpStatus.BAD_REQUEST, message);
    }
}
