package com.mirim.backend.DTO;

// 6-2. AI 진단 이력 쿼리 결과를 받는 프로젝션 (별칭 = getter 이름)
public interface AiLogRow_DTO {
    Integer getAiLogId();
    String getAiLogDate();
    String getUserText();
    String getAiText();
}
