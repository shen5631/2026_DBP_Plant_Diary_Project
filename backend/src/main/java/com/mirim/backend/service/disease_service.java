package com.mirim.backend.service;

import com.mirim.backend.DTO.DiseaseClearResponse_DTO;
import com.mirim.backend.DTO.DiseaseLogResponse_DTO;
import com.mirim.backend.DTO.DiseaseLogRow_DTO;
import com.mirim.backend.DTO.DiseaseResponse_DTO;
import com.mirim.backend.DTO.patch_clear_DTO;
import com.mirim.backend.DTO.post_disease_log_DTO;
import com.mirim.backend.exception.api_exception;
import com.mirim.backend.repository.disease_log_repository;
import com.mirim.backend.repository.disease_repository;
import com.mirim.backend.repository.plant_repository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class disease_service {

    private final disease_repository disease_repository;
    private final disease_log_repository disease_log_repository;
    private final plant_repository plant_repository;

    public disease_service(disease_repository disease_repository, disease_log_repository disease_log_repository, plant_repository plant_repository) {
        this.plant_repository = plant_repository;
        this.disease_repository = disease_repository;
        this.disease_log_repository = disease_log_repository;
    }

    public List<DiseaseResponse_DTO> get_disease_list(){
        return disease_repository.select_disease_list().stream()
                .map(r -> new DiseaseResponse_DTO(r.getDiseaseId(), r.getDiseaseName(), r.getDiseaseText()))
                .toList();
    }

    @Transactional
    public int post_disease_log(int plantId, post_disease_log_DTO req){
        if (req == null || req.diseaseId() == null) throw bad("질병을 선택해 주세요.");
        if (req.diseaseDate() == null) throw bad("질병 발생일을 입력해 주세요.");
        if (req.diseaseDate().isAfter(LocalDate.now())) throw bad("질병 발생일은 오늘 이후일 수 없어요.");

        // 식물 확인 (404). 존재하지 않는 질병은 DB의 FK(fk_dlog_disease)가 막는다
        String startDate = disease_log_repository.select_plant_start_date(plantId);
        if (startDate == null) throw new api_exception(HttpStatus.NOT_FOUND, "식물을 찾을 수 없습니다.");

        if (req.diseaseDate().isBefore(LocalDate.parse(startDate)))
            throw bad("키우기 시작한 날(" + startDate + ")보다 이전에는 질병이 생길 수 없어요.");

        // 같은 질병이 아직 낫지 않은 채로 있으면 중복 등록을 막는다 (409)
        if (disease_log_repository.count_unresolved(plantId, req.diseaseId()) > 0)
            throw new api_exception(HttpStatus.CONFLICT, "이미 진행 중인 같은 질병이 있어요. 먼저 해결 처리해 주세요.");

        disease_log_repository.insert_disease_log(plantId, req);
        return plant_repository.select_last_insert_id();
    }

    public List<DiseaseLogResponse_DTO> get_disease_log_list(int plantId){
        // 식물이 없으면 빈 배열이 아니라 404로 알려준다
        if (disease_log_repository.select_plant_start_date(plantId) == null)
            throw new api_exception(HttpStatus.NOT_FOUND, "식물을 찾을 수 없습니다.");

        return disease_log_repository.select_disease_log_list(plantId).stream()
                .map(this::to_response)
                .toList();
    }

    @Transactional
    public DiseaseClearResponse_DTO clear_disease(int diseaseLogId, patch_clear_DTO req){
        if (req == null || req.clearDate() == null) throw bad("해결일을 입력해 주세요.");
        if (req.clearDate().isAfter(LocalDate.now())) throw bad("해결일은 오늘 이후일 수 없어요.");

        DiseaseLogRow_DTO log = disease_log_repository.select_disease_log(diseaseLogId)
                .orElseThrow(() -> new api_exception(HttpStatus.NOT_FOUND, "질병 기록을 찾을 수 없습니다."));

        if (log.getClearDate() != null)
            throw new api_exception(HttpStatus.CONFLICT, "이미 해결 처리된 기록이에요.");
        if (req.clearDate().isBefore(LocalDate.parse(log.getDiseaseDate())))
            throw bad("해결일은 질병 발생일(" + log.getDiseaseDate() + ")보다 빠를 수 없어요.");

        disease_log_repository.update_clear_date(diseaseLogId, req.clearDate());
        return new DiseaseClearResponse_DTO(diseaseLogId, req.clearDate().toString());
    }

    private DiseaseLogResponse_DTO to_response(DiseaseLogRow_DTO r) {
        return new DiseaseLogResponse_DTO(
                r.getDiseaseLogId(), r.getDiseaseId(), r.getDiseaseName(),
                r.getDiseaseDate(), r.getClearDate(),
                r.getClearDate() != null);          // 해결일이 있으면 해결됨
    }

    private api_exception bad(String message) {
        return new api_exception(HttpStatus.BAD_REQUEST, message);
    }
}
