/* 내 정원 (index.html) - API 연동
   GET /api/plants, GET /api/plants/{id}, GET /api/plants/{id}/diseases, POST /api/plants/{id}/waters */

let plants = [];                                   // loadGarden() 결과 (목록 + 상세 합침)
let selectedId = Number(getParam("id")) || null;
const diseaseCache = {};                           // { plantId: 질병 이력 }

const $ = (id) => document.getElementById(id);
const current = () => plants.find((p) => p.plantId === selectedId);

// ---------- 그리기 ----------
function renderSwitcher() {
  const items = plants.map((p) => {
    const sel = p.plantId === selectedId;
    return `<button class="switch${sel ? " selected" : ""}" data-id="${p.plantId}" aria-label="${p.nickname} 선택">
      ${avatarHtml(p, 56, 45, 50, sel ? 4 : 6)}<span>${p.nickname}</span></button>`;
  }).join("");
  $("switcher").innerHTML = items + `
    <a class="switch" href="plant-add.html" aria-label="식물 추가">
      <span class="add">${icon("plus", 22)}</span><span>추가</span></a>`;
}

function renderHero() {
  const p = current();
  const idx = stageIdxOf(p);
  const progress = STAGES.map((s, i) =>
    `<div class="seg-item ${i < idx ? "done" : i === idx ? "now" : ""}"><span class="bar"></span><span>${s.name}</span></div>`
  ).join("");
  const caption = p.daysToNextStage === null || p.daysToNextStage === undefined
    ? "다 자랐어요! 성숙 단계예요"
    : `${STAGES[Math.min(idx + 1, STAGES.length - 1)].name} 단계까지 ${p.daysToNextStage}일 남았어요`;

  const hero = $("hero");
  hero.dataset.id = p.plantId;
  hero.innerHTML = `
    <div class="scene">${plantImgOf(p, 195, 214)}</div>
    <div class="info">
      <div class="name-row">
        <div class="name"><h3>${p.nickname}</h3><div class="meta">${p.speciesName} · ${p.locationName}</div></div>
        <span class="water-pill">${icon("drop-16", 16)}${dDayText(p.dDay)}</span>
      </div>
      <div class="progress">${progress}</div>
      <p class="caption">${caption}</p>
    </div>`;
}

// 요약 3칸 (다음 물주기 / 햇빛 / 질병)
function renderStats() {
  const p = current();
  const diff = LIGHT_RANK[p.lightLocation] - LIGHT_RANK[p.sunlight];
  const lightText = diff === 0 ? "햇빛 딱 좋아요" : diff > 0 ? "햇빛이 넉넉해요" : "햇빛이 부족해요";
  const logs = diseaseCache[p.plantId];                       // 아직 불러오기 전이면 undefined
  const open = logs ? logs.find((l) => !l.resolved) : null;

  $("stats").innerHTML = `
    <div class="stat">${icon("drop-stat", 22)}<span class="value">${dDayText(p.dDay)}</span><span class="label">다음 물주기</span></div>
    <div class="stat">${icon("sun", 22)}<span class="value">${p.lightLocation}</span><span class="label">${lightText}</span></div>
    <div class="stat">${icon("heart-stat", 22)}<span class="value">${logs ? (open ? "치료 중" : "튼튼") : "…"}</span><span class="label">${open ? open.diseaseName : "질병 없음"}</span></div>`;
}

// 목마른 친구들 (서버가 계산한 thirsty = 다음 물주기일이 오늘이거나 지난 식물)
function renderThirsty() {
  const thirsty = plants.filter((p) => p.thirsty);
  $("thirsty-count").textContent = thirsty.length;
  const box = $("thirsty-list");
  if (!thirsty.length) {
    box.innerHTML = `<div class="card empty-note">모두 촉촉해요! 물 줄 친구가 없어요 💧</div>`;
    return;
  }
  box.innerHTML = thirsty.map((p) => {
    const sub = p.dDay === 0 ? "오늘이 물 주는 날이에요" : `${-p.dDay}일 지났어요`;
    return `<div class="thirsty-item">
      ${avatarHtml(p, 48, 39, 43, 5)}
      <div class="info"><b>${p.nickname}</b><span>${p.speciesName} · ${sub}</span></div>
      <button class="btn" data-water="${p.plantId}">물 줬어요</button></div>`;
  }).join("");
}

function renderAll() {
  if (!plants.length) { renderEmpty(); return; }
  if (!current()) selectedId = plants[0].plantId;
  renderSwitcher(); renderHero(); renderStats(); renderThirsty();
  loadDisease(selectedId);
}

function renderEmpty() {
  $("switcher").innerHTML = `<a class="switch" href="plant-add.html"><span class="add">${icon("plus", 22)}</span><span>추가</span></a>`;
  $("hero").innerHTML = `<div class="info" style="align-items:center;text-align:center;padding:32px 18px">
    <h3 style="font-size:19px">아직 정원이 비어 있어요</h3>
    <p class="caption">첫 번째 식물을 등록해 보세요</p>
    <a class="btn" href="plant-add.html" style="margin-top:8px">식물 등록하기</a></div>`;
  $("hero").style.cursor = "default";
  $("stats").innerHTML = "";
  $("thirsty-count").textContent = 0;
  $("thirsty-list").innerHTML = "";
}

// ---------- 서버 호출 ----------
async function loadDisease(plantId) {
  if (diseaseCache[plantId]) return;
  try {
    diseaseCache[plantId] = await API.diseaseLogs(plantId);
    if (plantId === selectedId) renderStats();
  } catch (e) { /* 질병 칸만 비워 둔다 */ }
}

async function load() {
  showLoading($("hero"));
  try {
    plants = await loadGarden();
    $("hero").innerHTML = "";
    renderAll();
  } catch (e) {
    showError($("hero"), e, load);
  }
}

document.addEventListener("click", async (e) => {
  const sw = e.target.closest(".switch[data-id]");
  if (sw) { selectedId = Number(sw.dataset.id); renderAll(); return; }

  const water = e.target.closest("[data-water]");
  if (water) {                                   // 물 줬어요: 오늘 날짜, 종의 권장 물 양으로 기록
    const p = plants.find((x) => x.plantId === Number(water.dataset.water));
    water.disabled = true;
    try {
      const r = await API.addWater(p.plantId, { waterDate: todayStr(), waterMl: p.waterSize });
      showToast(r.warning ? r.warningMessage : `${p.nickname}에게 물을 줬어요 (${p.waterSize}ml)`);
      plants = await loadGarden();
      renderAll();
    } catch (err) {
      showToast(err.message);
      water.disabled = false;
    }
    return;
  }

  if (e.target.closest("#hero") && current()) location.href = `plant-detail.html?id=${$("hero").dataset.id}`;
});

load();
