/* 질병 관리 (disease.html): 질병 기록 / 질병 이력·해결 처리 / AI 상태 진단 - API 연동
   GET /api/diseases, POST·GET /api/plants/{id}/diseases, PATCH /api/disease-logs/{id}/clear,
   POST·GET /api/plants/{id}/ai-diagnosis */

const TITLES = { record: "질병 기록", history: "질병 이력 · 해결", ai: "AI 상태 진단" };
let view = TITLES[location.hash.slice(1)] ? location.hash.slice(1) : "record";

let plants = [];                          // 내 식물
let diseases = [];                        // 질병 목록 (GET /api/diseases)
let allLogs = null;                       // 모든 식물의 질병 기록 (식물 정보 포함). null이면 아직 안 불러옴
let loaded = false;

let pickedId = null;                      // 누가 아파요? (질병 기록)
let diseaseId = null;                     // 선택한 증상
let diseaseDate = todayStr();
let aiPlantId = null;                     // AI 진단 대상 식물
let aiState = "idle";                     // idle | loading | done
let aiResult = null;                      // 방금 받은 진단
let aiPast = null;                        // 지난 진단 기록 (6-2)
let aiSymptom = "";                       // 입력 중인 증상 설명
const aiCtx = {};                         // { plantId: { waters, logs } } AI에게 보내는 기록 요약용

const $view = document.getElementById("view");
const plantOf = (id) => plants.find((p) => p.plantId === id);
const diseaseOf = (id) => diseases.find((d) => d.diseaseId === id);

/* ---------------- 데이터 ---------------- */
async function loadBase() {
  [plants, diseases] = await Promise.all([loadGarden(), API.diseases()]);
  loaded = true;
  if (!plantOf(pickedId)) pickedId = plants.length ? plants[0].plantId : null;
  if (!plantOf(aiPlantId)) aiPlantId = pickedId;
  if (!diseaseOf(diseaseId)) diseaseId = diseases.length ? diseases[0].diseaseId : null;
}

async function loadLogs() {
  const lists = await Promise.all(plants.map((p) => API.diseaseLogs(p.plantId)));
  allLogs = lists.flatMap((logs, i) => logs.map((l) => ({ ...l, plantId: plants[i].plantId })));
}

/* ---------------- 질병 기록 ---------------- */
function renderRecord() {
  if (!plants.length) { $view.innerHTML = `<div class="card empty-note">먼저 식물을 등록해 주세요 🌱<div style="margin-top:12px"><a class="btn" href="plant-add.html">식물 등록하기</a></div></div>`; return; }
  const cards = diseases.map((d) => {
    const sel = d.diseaseId === diseaseId;
    return `<button type="button" class="dis-card${sel ? " selected" : ""}" data-disease="${d.diseaseId}">
      <span class="t"><b></b>${sel ? `<span class="check">${icon("check-11-white", 11)}</span>` : ""}</span><p></p></button>`;
  }).join("") + `<button type="button" class="dis-card add" data-add-disease="1">${icon("plus-grey-20", 20)}<span>새 질병 추가</span></button>`;

  $view.innerHTML = `
    <section class="who">
      <div class="section-title"><h2>누가 아파요?</h2></div>
      <div class="switcher">${plantPickerHtml(plants, pickedId)}</div>
    </section>
    <section class="section">
      <div class="section-title"><h2>어떤 증상인가요?</h2></div>
      <div class="disease-grid">${cards}</div>
    </section>
    <div class="field"><label for="d-date">발생일</label><input id="d-date" type="date" value="${diseaseDate}" max="${todayStr()}"></div>
    <button type="button" id="record-btn" class="btn clay full">기록하기</button>
    <button type="button" class="card link-card" data-go-ai="1">
      <span class="circle">${icon("spark-18", 18)}</span>
      <span class="info"><b>원인을 잘 모르겠다면?</b><span>내 기록으로 AI가 원인을 추정해줘요</span></span>
      ${icon("chev-ink-18", 18)}
    </button>`;
  // 서버가 준 글은 textContent로 넣는다
  $view.querySelectorAll(".dis-card[data-disease]").forEach((el, i) => {
    el.querySelector("b").textContent = diseases[i].diseaseName;
    el.querySelector("p").textContent = diseases[i].diseaseText || "";
  });
}

async function recordDisease() {
  const p = plantOf(pickedId);
  const date = document.getElementById("d-date").value;
  if (!diseaseId) return showToast("증상을 골라 주세요");
  if (!date) return showToast("질병 발생일을 입력해 주세요");
  if (date > todayStr()) return showToast("질병 발생일은 오늘 이후일 수 없어요");
  if (date < p.startDate) return showToast("키우기 시작한 날보다 이전에는 질병이 생길 수 없어요");

  const btn = document.getElementById("record-btn");
  btn.disabled = true;
  try {
    await API.addDiseaseLog(pickedId, { diseaseId, diseaseDate: date });
    diseaseDate = todayStr();
    allLogs = null;
    showToast(`${p.nickname}의 ${diseaseOf(diseaseId).diseaseName} 기록을 저장했어요`);
    view = "history"; history.replaceState(null, "", "#history"); render();
  } catch (e) {
    showToast(e.message);
    btn.disabled = false;
  }
}

/* ---------------- 질병 이력 · 해결 처리 ---------------- */
function renderHistory() {
  const open = allLogs.filter((l) => !l.resolved).sort((a, b) => (a.diseaseDate < b.diseaseDate ? 1 : -1));
  const done = allLogs.filter((l) => l.resolved).sort((a, b) => (a.clearDate < b.clearDate ? 1 : -1));

  const openRows = open.map((l) => {
    const p = plantOf(l.plantId);
    return `<div class="card open-item">${avatarHtml(p, 46, 37, 41)}
      <div class="info"><div class="name"><b class="t-nick"></b><span class="pill t-disease"></span></div>
        <span>${formatMonthDay(l.diseaseDate)}부터 · ${daysBetween(l.diseaseDate) + 1}일째</span></div>
      <button type="button" class="btn" data-clear="${l.diseaseLogId}">다 나았어요</button></div>`;
  }).join("");

  const doneRows = done.map((l) => {
    const p = plantOf(l.plantId);
    const span = daysBetween(l.diseaseDate, new Date(l.clearDate + "T00:00:00"));
    return `<div class="done-row">${avatarHtml(p, 40, 33, 36, 3)}
      <div class="info"><b class="t-line"></b><span>${formatMonthDay(l.diseaseDate)} → ${formatMonthDay(l.clearDate)} · ${span}일</span></div>
      <span class="ok">${icon("check-13", 13)}</span></div>`;
  }).join("");

  $view.innerHTML = `
    <div class="sum-cards">
      <div class="card sum-card"><span class="circle bg-clay-soft">${icon("heart-18", 18)}</span><div><b>${open.length}건</b><span>아직 아파요</span></div></div>
      <div class="card sum-card"><span class="circle bg-leaf">${icon("check-18", 18)}</span><div><b>${done.length}건</b><span>다 나았어요</span></div></div>
    </div>
    <section class="section">
      <div class="section-title"><h2>아직 아파요</h2><span class="sub">빨리 나아라!</span></div>
      ${openRows || `<div class="card empty-note">아픈 식물이 없어요. 모두 튼튼해요!</div>`}
    </section>
    <section class="section">
      <div class="section-title"><h2>다 나았어요</h2></div>
      <div class="card list-card">${doneRows || `<div class="empty-note">아직 해결한 질병이 없어요</div>`}</div>
    </section>`;

  $view.querySelectorAll(".open-item").forEach((el, i) => {
    el.querySelector(".t-nick").textContent = plantOf(open[i].plantId).nickname;
    el.querySelector(".t-disease").textContent = open[i].diseaseName;
  });
  $view.querySelectorAll(".done-row").forEach((el, i) => {
    el.querySelector(".t-line").textContent = `${plantOf(done[i].plantId).nickname} · ${done[i].diseaseName}`;
  });
}

async function clearDisease(btn) {
  const id = Number(btn.dataset.clear);
  const log = allLogs.find((l) => l.diseaseLogId === id);
  const p = plantOf(log.plantId);
  const ok = await confirmDialog({
    title: `${p.nickname}의 ${log.diseaseName}${hasBatchim(log.diseaseName) ? "이" : "가"} 나았나요?`,
    text: `해결일은 오늘(${formatMonthDay(todayStr())})로 기록돼요.`, okLabel: "다 나았어요",
  });
  if (!ok) return;
  btn.disabled = true;
  try {
    await API.clearDisease(id, { clearDate: todayStr() });
    showToast(`${p.nickname}${ga(p.nickname)} 다 나았어요!`);
    await loadLogs();
    renderHistory();
  } catch (e) {
    showToast(e.message);
    btn.disabled = false;
  }
}

/* ---------------- AI 상태 진단 ---------------- */
async function loadAiContext(plantId) {
  if (!aiCtx[plantId]) {
    const [waters, logs] = await Promise.all([API.waters(plantId), API.diseaseLogs(plantId)]);
    aiCtx[plantId] = { waters, logs };
  }
  return aiCtx[plantId];
}

// AI에게 보내는 기록 요약 (서버가 같은 정보를 모아서 AI에 보낸다)
function aiSummary(p, ctx) {
  const gap = avgWaterGap(ctx.waters);
  const last = ctx.waters[0];
  const open = ctx.logs.find((l) => !l.resolved);
  return [
    ["권장 물주기", `${p.water}일마다`, false],
    ["최근 평균 간격", gap === null ? "기록 부족" : `${gap}일마다`, gap !== null && gap * 2 < p.water],
    ["마지막 물 준 날", last ? (daysBetween(last.waterDate) === 0 ? "오늘" : `${daysBetween(last.waterDate)}일 전`) : "기록 없음", false],
    ["최근 물 양", last ? `${last.waterMl}ml (권장 ${p.waterSize}ml)` : "기록 없음", !!last && last.waterMl * 2 > p.waterSize * 3],
    ["필요 빛 / 위치 빛", `${p.sunlight} / ${p.lightLocation}`, LIGHT_RANK[p.lightLocation] < LIGHT_RANK[p.sunlight]],
    ["질병 이력", open ? `${open.diseaseName} 진행 중` : "없음", !!open],
  ];
}

// AI가 준 글을 "원인 / 판단 근거 / 이렇게 해보세요 / 다른 가능성"으로 나눈다 (서버 프롬프트의 고정 형식)
function parseDiagnosis(text) {
  const r = { cause: "", reasons: [], actions: [], other: "" };
  let section = null;
  const bullet = (s) => s.replace(/^[-·•*]\s*/, "").trim();
  text.split(/\r?\n/).map((l) => l.trim()).filter(Boolean).forEach((line) => {
    let m;
    if ((m = line.match(/^가장 의심되는 원인\s*[:：]\s*(.*)$/))) { r.cause = m[1]; section = null; }
    else if (/^판단 근거\s*[:：]?$/.test(line)) section = "reasons";
    else if (/^이렇게 해보세요\s*[:：]?$/.test(line)) section = "actions";
    else if ((m = line.match(/^다른 가능성\s*[:：]\s*(.*)$/))) { r.other = m[1]; section = null; }
    else if (section) r[section].push(bullet(line));
  });
  r.ok = !!r.cause && (r.reasons.length || r.actions.length);
  return r;
}

async function renderAi() {
  if (!plants.length) { $view.innerHTML = `<div class="card empty-note">먼저 식물을 등록해 주세요 🌱<div style="margin-top:12px"><a class="btn" href="plant-add.html">식물 등록하기</a></div></div>`; return; }
  const p = plantOf(aiPlantId);
  let ctx;
  try { ctx = await loadAiContext(aiPlantId); } catch (e) { return showError($view, e, renderAi); }
  if (aiPast === null || aiPast.plantId !== aiPlantId) {
    try { aiPast = { plantId: aiPlantId, list: await API.diagnoses(aiPlantId) }; } catch (e) { aiPast = { plantId: aiPlantId, list: [] }; }
  }
  const rows = aiSummary(p, ctx).map(([k, v, warn]) => `<div class="s-row"><span>${k}</span><b class="${warn ? "warn" : ""}">${v}</b></div>`).join("");

  let result = "";
  if (aiState === "loading") {
    result = `<div class="card diag"><div class="loading-row"><span class="spinner"><span class="ring"></span><span class="arc"></span></span>
      <div><h3 id="ai-loading"></h3><p>보통 3~5초 걸려요</p></div></div></div>`;
  } else if (aiState === "done" && aiResult) {
    const r = parseDiagnosis(aiResult.aiText);
    result = r.ok ? `<div class="card diag">
      <div class="head"><span class="badge">${icon("spark-white", 14)}AI 진단</span></div>
      <div class="cause"><small>가장 의심되는 원인</small><strong>${escapeHtml(r.cause)}</strong></div>
      <div class="block"><h4>판단 근거</h4>${r.reasons.map((t) => `<p>· ${escapeHtml(t)}</p>`).join("")}</div>
      <div class="block"><h4>이렇게 해보세요</h4>${r.actions.map((t) => `<p>· ${escapeHtml(t)}</p>`).join("")}</div>
      ${r.other ? `<p class="other">다른 가능성 · ${escapeHtml(r.other)}</p>` : ""}</div>`
      : `<div class="card diag"><div class="head"><span class="badge">${icon("spark-white", 14)}AI 진단</span></div>
         <p style="font-size:14px;line-height:1.6;white-space:pre-wrap">${escapeHtml(aiResult.aiText)}</p></div>`;
    result += `<div class="disclaimer">${icon("alert-16", 16)}<span>참고용이며 정확한 진단이 아니에요</span></div>`;
  }

  const past = aiPast.list.length ? `
    <section class="section">
      <div class="section-title"><h2>지난 진단</h2><span class="sub">${aiPast.list.length}건</span></div>
      <div class="card list-card">${aiPast.list.slice(0, 5).map(() => `<div class="done-row" style="align-items:flex-start"><div class="info"><b class="p-user"></b><span class="p-date"></span></div></div>`).join("")}</div>
    </section>` : "";

  $view.innerHTML = `
    <div class="card target">${avatarHtml(p, 50, 41, 45)}
      <div class="info"><b class="t-nick"></b><span>${p.speciesName} · ${p.locationName} · ${p.daysGrown}일째</span></div>
      <button type="button" class="change" data-change-plant="1">바꾸기</button></div>
    <div class="card symptom"><label for="symptom">지금 어떤 상태인가요?</label>
      <textarea id="symptom" rows="2" maxlength="1000" placeholder="예: 줄기 아래쪽이 물렁하고 노랗게 변했어요."></textarea></div>
    <section class="summary"><div class="head">AI에게 보내는 기록 요약</div>${rows}</section>
    <button type="button" id="ai-btn" class="btn full"${aiState === "loading" ? " disabled" : ""}>AI에게 물어보기</button>
    ${result}
    ${past}`;

  $view.querySelector(".t-nick").textContent = p.nickname;
  $view.querySelector("#symptom").value = aiSymptom;
  if (aiState === "loading") $view.querySelector("#ai-loading").textContent = `AI가 ${p.nickname}의 상태를 살펴보고 있어요`;
  $view.querySelectorAll("section .done-row").forEach((el, i) => {
    const d = aiPast.list[i];
    el.querySelector(".p-user").textContent = d.userText;
    el.querySelector(".p-date").textContent = formatMonthDay(d.aiLogDate);
  });
}

async function askAi() {
  const text = document.getElementById("symptom").value.trim();
  if (!text) { showToast("증상을 설명해 주세요"); document.getElementById("symptom").focus(); return; }
  if (text.length > 1000) return showToast("증상 설명은 1000자 이하로 입력해 주세요");
  aiSymptom = text; aiState = "loading"; await renderAi();
  try {
    aiResult = await API.diagnose(aiPlantId, text);          // 서버가 기록을 모아 Gemini에 물어보고 ai_log에 저장한다
    aiState = "done";
    aiSymptom = "";
    aiPast = null;                                           // 지난 진단 목록을 다시 불러온다
  } catch (e) {
    aiState = "idle";
    showToast(e.message);
  }
  await renderAi();
  const diag = document.querySelector(".diag");
  if (diag && aiState === "done") diag.scrollIntoView({ behavior: "smooth", block: "center" });
}

/* ---------------- 공통 ---------------- */
async function render() {
  document.getElementById("title").textContent = TITLES[view];
  document.querySelectorAll(".subnav .seg").forEach((b) => b.classList.toggle("active", b.dataset.view === view));
  try {
    if (!loaded) { showLoading($view); await loadBase(); }
    if (view === "history") {
      if (allLogs === null) { showLoading($view); await loadLogs(); }
      renderHistory();
    } else if (view === "ai") await renderAi();
    else renderRecord();
  } catch (e) {
    showError($view, e, render);
  }
}

document.addEventListener("click", (e) => {
  const t = e.target;
  const seg = t.closest(".subnav .seg");
  if (seg) { view = seg.dataset.view; history.replaceState(null, "", "#" + view); render(); return; }

  const pick = t.closest("[data-pick]");
  if (pick) { pickedId = Number(pick.dataset.pick); renderRecord(); return; }
  const dis = t.closest("[data-disease]");
  if (dis) { diseaseId = Number(dis.dataset.disease); diseaseDate = document.getElementById("d-date").value || diseaseDate; renderRecord(); return; }
  if (t.closest("[data-add-disease]")) { showToast("새 질병 추가는 곧 연결할 거예요"); return; }
  if (t.closest("#record-btn")) { recordDisease(); return; }
  if (t.closest("[data-go-ai]")) { view = "ai"; aiPlantId = pickedId; aiState = "idle"; history.replaceState(null, "", "#ai"); render(); return; }

  const clear = t.closest("[data-clear]");
  if (clear) { clearDisease(clear); return; }

  if (t.closest("[data-change-plant]")) {      // 바꾸기: 다음 식물로 돌아가며 선택
    const i = plants.findIndex((p) => p.plantId === aiPlantId);
    aiPlantId = plants[(i + 1) % plants.length].plantId; aiState = "idle"; aiSymptom = ""; renderAi(); return;
  }
  if (t.closest("#ai-btn")) askAi();
});

window.addEventListener("hashchange", () => {
  const h = location.hash.slice(1);
  if (TITLES[h]) { view = h; render(); }
});

render();
