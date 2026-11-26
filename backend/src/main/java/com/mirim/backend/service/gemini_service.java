package com.mirim.backend.service;

import com.mirim.backend.exception.api_exception;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;

// Gemini REST API를 호출해서 식물 재배 정보를 받아오는 서비스 (DB는 사용하지 않는다)
@Service
public class gemini_service {

    private static final Logger log = LoggerFactory.getLogger(gemini_service.class);
    private static final JsonMapper mapper = JsonMapper.builder().build();

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    @Value("${gemini.api-key:}")
    private String apiKey;

    @Value("${gemini.model:gemini-flash-lite-latest}")
    private String model;

    @Value("${gemini.base-url:https://generativelanguage.googleapis.com/v1beta}")
    private String baseUrl;

    // AI가 돌려준 값 (검증은 species_service에서 한다)
    public record Result(boolean found, String scientific, Integer water, Integer waterSize, String sunlight) {}

    public Result lookup_species(String plantName) {
        String key = clean_key(apiKey);
        if (key.isBlank()) {
            throw new api_exception(HttpStatus.BAD_GATEWAY,
                    "AI 기능이 설정되지 않았어요. 서버의 GEMINI_API_KEY 환경변수를 확인해 주세요.");
        }

        String requestBody = mapper.writeValueAsString(build_request(plantName));
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + "/models/" + model + ":generateContent"))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", key)             // 키는 URL이 아니라 헤더로 보낸다
                .POST(HttpRequest.BodyPublishers.ofString(requestBody, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = send_with_retry(request);

        if (response.statusCode() != 200) {
            String detail = response.body() == null ? "" : response.body().replaceAll("\\s+", " ");
            log.warn("Gemini 응답 오류: HTTP {} {}", response.statusCode(),
                    detail.length() > 300 ? detail.substring(0, 300) : detail);
            throw ai_failed("AI 호출에 실패했어요. (" + response.statusCode() + ")");
        }

        try {
            JsonNode root = mapper.readTree(response.body());
            String text = root.path("candidates").path(0).path("content").path("parts").path(0).path("text").asString("");
            if (text.isBlank()) throw ai_failed("AI가 빈 응답을 돌려줬어요.");

            JsonNode json = mapper.readTree(text);
            boolean found = json.path("found").asBoolean(false);
            return new Result(
                    found,
                    json.path("scientific").isString() ? json.path("scientific").asString() : null,
                    json.path("water").isNumber() ? json.path("water").intValue() : null,
                    json.path("waterSize").isNumber() ? json.path("waterSize").intValue() : null,
                    json.path("sunlight").isString() ? json.path("sunlight").asString() : null
            );
        } catch (api_exception e) {
            throw e;
        } catch (RuntimeException e) {
            log.warn("Gemini 응답 해석 실패: {}", e.getClass().getSimpleName());
            throw ai_failed("AI 응답을 해석하지 못했어요.");
        }
    }

    // 요청 본문: JSON 형식과 항목을 고정(responseSchema)해서 받는다
    private Map<String, Object> build_request(String plantName) {
        String safeName = plantName.replaceAll("[\"\\r\\n]", " ").trim();
        String prompt = """
                식물 이름: "%s"
                이 식물을 집에서 키울 때의 정보를 알려줘.
                실제로 존재하는 식물(또는 흔히 부르는 식물 이름)이 아니면 found를 false로 하고 나머지는 비워둬.
                - scientific: 학명 (라틴어)
                - water: 물을 주는 주기 (일 단위 정수, 1~60)
                - waterSize: 한 번에 주는 물의 양 (ml 단위 정수)
                - sunlight: 최소 햇빛량 (양지, 반양지, 음지 중 하나)
                """.formatted(safeName);

        Map<String, Object> schema = Map.of(
                "type", "OBJECT",
                "properties", Map.of(
                        "found", Map.of("type", "BOOLEAN"),
                        "scientific", Map.of("type", "STRING"),
                        "water", Map.of("type", "INTEGER"),
                        "waterSize", Map.of("type", "INTEGER"),
                        "sunlight", Map.of("type", "STRING", "enum", List.of("양지", "반양지", "음지"))
                ),
                // 모든 항목을 필수로 해서 AI가 값을 빼먹지 않게 한다 (found=false면 나머지는 무시한다)
                "required", List.of("found", "scientific", "water", "waterSize", "sunlight")
        );

        return Map.of(
                "contents", List.of(Map.of("parts", List.of(Map.of("text", prompt)))),
                "generationConfig", Map.of(
                        "responseMimeType", "application/json",
                        "responseSchema", schema,
                        "temperature", 0.2
                )
        );
    }

    // 모델이 일시적으로 바쁠 때(429, 503)는 1초 뒤에 한 번만 다시 시도한다
    private HttpResponse<String> send_with_retry(HttpRequest request) {
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() == 429 || response.statusCode() == 503) {
                log.warn("Gemini 일시적 오류 HTTP {}, 1초 뒤 재시도", response.statusCode());
                Thread.sleep(1000);
                response = client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            }
            return response;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw ai_failed("AI 호출이 중단되었어요.");
        } catch (IOException e) {
            log.warn("Gemini 호출 실패: {}", e.getClass().getSimpleName());
            throw ai_failed("AI 서버에 연결하지 못했어요.");
        }
    }

    // .env(.properties 형식)는 값을 감싼 따옴표를 벗겨주지 않는다.
    // 자바스크립트에서 복사한 `"키";` 같은 값도 들어올 수 있어서 앞뒤의 공백, 따옴표, 세미콜론, 쉼표를 제거한다
    private String clean_key(String raw) {
        if (raw == null) return "";
        String k = raw.trim();
        String junk = "\"';, \t";
        int start = 0, end = k.length();
        while (start < end && junk.indexOf(k.charAt(start)) >= 0) start++;
        while (end > start && junk.indexOf(k.charAt(end - 1)) >= 0) end--;
        return k.substring(start, end);
    }

    private api_exception ai_failed(String message) {
        return new api_exception(HttpStatus.BAD_GATEWAY, message);
    }
}
