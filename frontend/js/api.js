/* =========================================================
   백엔드 API 호출 (fetch)
   - 주소는 기본 http://localhost:8080/api
   - 다른 주소를 쓰려면 주소 끝에 ?api=http://localhost:8081/api 를 붙여서 한 번 열면 기억한다
   ========================================================= */

const API_BASE = (() => {
  const fromUrl = new URLSearchParams(location.search).get("api");
  try {
    if (fromUrl) localStorage.setItem("apiBase", fromUrl);
    return localStorage.getItem("apiBase") || "http://localhost:8080/api";
  } catch (e) {
    return fromUrl || "http://localhost:8080/api";
  }
})();

class ApiError extends Error {
  constructor(status, message) { super(message); this.status = status; }
}

// 공통 호출: 성공하면 JSON(없으면 null), 실패하면 ApiError(서버가 준 message 포함)
async function api(method, path, body) {
  let res;
  try {
    res = await fetch(API_BASE + path, {
      method,
      headers: body !== undefined ? { "Content-Type": "application/json" } : undefined,
      body: body !== undefined ? JSON.stringify(body) : undefined,
    });
  } catch (e) {
    throw new ApiError(0, "서버에 연결할 수 없어요. 백엔드가 켜져 있는지 확인해 주세요.");
  }
  if (res.status === 204) return null;
  let data = null;
  try { data = await res.json(); } catch (e) { /* 본문이 없는 응답 */ }
  if (!res.ok) throw new ApiError(res.status, (data && data.message) || `요청에 실패했어요 (${res.status})`);
  return data;
}

// 엔드포인트별 함수 (API 명세서 번호)
const API = {
  // 1. 내 식물
  plants:        ()           => api("GET", "/plants"),
  plant:         (id)         => api("GET", `/plants/${id}`),
  addPlant:      (body)       => api("POST", "/plants", body),
  deletePlant:   (id)         => api("DELETE", `/plants/${id}`),
  growth:        (id)         => api("GET", `/plants/${id}/growth`),
  // 2. 식물 종
  species:       (keyword)    => api("GET", "/species" + (keyword ? `?keyword=${encodeURIComponent(keyword)}` : "")),
  aiLookup:      (plantName)  => api("POST", "/species/ai-lookup", { plantName }),
  addSpecies:    (body)       => api("POST", "/species", body),
  // 3. 위치
  locations:     ()           => api("GET", "/locations"),
  addLocation:   (body)       => api("POST", "/locations", body),
  // 4. 물주기
  addWater:      (id, body)   => api("POST", `/plants/${id}/waters`, body),
  waters:        (id, limit)  => api("GET", `/plants/${id}/waters` + (limit ? `?limit=${limit}` : "")),
  // 5. 질병
  diseases:      ()           => api("GET", "/diseases"),
  addDiseaseLog: (id, body)   => api("POST", `/plants/${id}/diseases`, body),
  diseaseLogs:   (id)         => api("GET", `/plants/${id}/diseases`),
  clearDisease:  (logId, body) => api("PATCH", `/disease-logs/${logId}/clear`, body),
  // 6. AI 진단
  diagnose:      (id, userText) => api("POST", `/plants/${id}/ai-diagnosis`, { userText }),
  diagnoses:     (id)         => api("GET", `/plants/${id}/ai-diagnosis`),
};
