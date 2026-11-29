package com.mirim.backend.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.Map;

// 모든 에러를 { "status": 404, "message": "..." } 형태로 통일한다
@RestControllerAdvice
public class global_exception_handler {

    @ExceptionHandler(api_exception.class)
    public ResponseEntity<Map<String, Object>> handleApi(api_exception e) {
        return body(e.getStatus(), e.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleNotReadable(HttpMessageNotReadableException e) {
        return body(HttpStatus.BAD_REQUEST, "요청 형식이 올바르지 않습니다. (JSON, 날짜는 yyyy-MM-dd)");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        return body(HttpStatus.BAD_REQUEST, "잘못된 값이 전달되었습니다: " + e.getName());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> handleIntegrity(DataIntegrityViolationException e) {
        // DB가 알려준 제약조건 이름(.sql의 CONSTRAINT 이름)으로 알맞은 메시지를 고른다
        String cause = String.valueOf(e.getMostSpecificCause().getMessage());
        if (cause.contains("uq_plant_nickname")) return body(HttpStatus.CONFLICT, "이미 사용 중인 닉네임이에요.");
        if (cause.contains("uq_species_name"))   return body(HttpStatus.CONFLICT, "이미 등록된 식물 종이에요.");
        if (cause.contains("fk_plant_species"))  return body(HttpStatus.NOT_FOUND, "식물 종을 찾을 수 없습니다.");
        if (cause.contains("fk_plant_location")) return body(HttpStatus.NOT_FOUND, "위치를 찾을 수 없습니다.");
        if (cause.contains("fk_dlog_disease"))   return body(HttpStatus.NOT_FOUND, "질병을 찾을 수 없습니다.");
        if (cause.contains("fk_dlog_plant") || cause.contains("fk_water_plant") || cause.contains("fk_ailog_plant"))
            return body(HttpStatus.NOT_FOUND, "식물을 찾을 수 없습니다.");
        return body(HttpStatus.CONFLICT, "데이터 제약 조건에 맞지 않습니다.");
    }

    private ResponseEntity<Map<String, Object>> body(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("status", status.value(), "message", message));
    }
}
