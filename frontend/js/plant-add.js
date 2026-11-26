/* 식물 등록 (plant-add.html) - API 연동
   AI로 찾기: GET /api/species?keyword= (DB 먼저) -> 없으면 POST /api/species/ai-lookup -> POST /api/species (저장)
   직접 입력: GET /api/locations, GET /api/species, POST /api/plants */

const $ = (id) => document.getElementById(id);
let speciesList = [];                       // 서버에 저장된 종 (GET /api/species)
let locations = [];                         // 서버의 위치 (GET /api/locations)
let current = null;                         // 지금 보여주는 종 (AI로 찾기 결과). speciesId가 없으면 아직 저장 전인 AI 결과
let selectedLocationId = null;              // 직접 입력에서 고른 위치
let searchSeq = 0;                          // 검색이 겹칠 때 마지막 검색만 반영하려고 쓰는 번호

// ---------------- 탭 전환 ----------------
function showTab(tab) {
  document.querySelectorAll(".seg").forEach((b) => {
    const on = b.dataset.tab === tab;
    b.classList.toggle("active", on);
    b.querySelector("img").src = tab === "ai"
      ? (b.dataset.tab === "ai" ? "assets/icons/spark-ink.svg" : "assets/icons/plus-grey-16.svg")
      : (b.dataset.tab === "ai" ? "assets/icons/spark-grey.svg" : "assets/icons/plus-ink-16.svg");
  });
  $("view-ai").style.display = tab === "ai" ? "flex" : "none";
  $("view-manual").style.display = tab === "manual" ? "flex" : "none";
}

// ---------------- AI로 찾기 ----------------
function setFlow(s1, s2, s3 = "확인 후 저장") {
  const arrow = `<img src="assets/icons/chev.svg" width="14" height="14" alt="">`;
  $("flow").innerHTML =
    `<span class="step ${s1.cls || ""}">${s1.text}</span>${arrow}` +
    `<span class="step ${s2.cls || ""}">${s2.text}</span>${arrow}` +
    `<span class="step">${s3}</span>`;
}

function specsHtml(sp, editable) {
  return `<div class="specs">
    <div class="spec"><img src="assets/icons/drop-spec.svg" width="18" height="18" alt="">
      ${editable ? `<input class="mini" id="e-water" type="number" min="1" max="60" value="${sp.water}">` : `<b>${sp.water}일마다</b>`}<span>물 주기</span></div>
    <div class="spec"><img src="assets/icons/drop-spec.svg" width="18" height="18" alt="">
      ${editable ? `<input class="mini" id="e-size" type="number" min="1" value="${sp.waterSize}">` : `<b>${sp.waterSize}ml</b>`}<span>1회 물 양</span></div>
    <div class="spec"><img src="assets/icons/half-spec.svg" width="18" height="18" alt="">
      ${editable
        ? `<select class="mini" id="e-sun">${["양지", "반양지", "음지"].map((s) => `<option${s === sp.sunlight ? " selected" : ""}>${s}</option>`).join("")}</select>`
        : `<b>${sp.sunlight}</b>`}<span>최소 햇빛</span></div>
  </div>`;
}

function resultCard(sp, fromDb, editable = false) {
  return `<div class="card result">
    <div class="head">
      <span class="badge${fromDb ? " db" : ""}"><img src="assets/icons/spark-white.svg" width="14" height="14" alt="">${fromDb ? "DB에 있어요" : "AI가 찾았어요"}</span>
      <span class="source${fromDb ? " db" : ""}">${fromDb ? "출처: 내 식물 DB" : "출처: AI"}</span>
    </div>
    <div class="species">
      <span class="thumb">${plantImg(0, 56, 62)}</span>
      <div><h3></h3><div class="sci"></div></div>
    </div>
    ${specsHtml(sp, editable)}
    <p class="note">${fromDb ? "AI를 쓰지 않았어요. 저장된 정보를 그대로 사용해요" : "값이 이상하면 저장 전에 고칠 수 있어요 (물주기는 1~60일)"}</p>
    <div class="actions">
      <button class="btn" data-act="use">${editable ? "수정 완료" : "이 정보로 등록"}</button>
      ${fromDb ? "" : `<button class="btn paper" data-act="${editable ? "cancel-edit" : "edit"}">${editable ? "취소" : "고칠래요"}</button>`}
    </div>
  </div>`;
}

// 종 이름과 학명은 서버/AI가 준 글이라 textContent로 넣는다 (태그가 실행되지 않게)
function fillSpeciesText(sp) {
  const h = $("result").querySelector(".species h3"), s = $("result").querySelector(".species .sci");
  if (h) h.textContent = sp.plantName;
  if (s) s.textContent = sp.scientific || "";
}

function renderIdle() {
  current = null;
  setFlow({ text: "DB에서 먼저 찾기" }, { text: "없으면 AI에게", cls: "on-berry" });
  $("result").innerHTML = "";
  $("existing").style.display = "";
  const box = $("chips");
  box.innerHTML = "";
  if (!speciesList.length) { box.innerHTML = `<span class="note" style="font-size:12px;color:var(--ink-soft)">아직 저장된 종이 없어요. 이름을 검색해서 AI로 찾아보세요</span>`; return; }
  speciesList.forEach((s) => {
    const b = document.createElement("button");
    b.type = "button"; b.className = "chip"; b.dataset.name = s.plantName;
    b.textContent = s.plantName + (s.source === "AI" ? " · AI" : "");
    box.appendChild(b);
  });
}

function renderLoading(name) {
  setFlow({ text: "DB에 없었어요", cls: "muted" }, { text: "AI에게 묻는 중", cls: "on-berry" });
  $("existing").style.display = "none";
  $("result").innerHTML = `<div class="card result">
    <div class="loading-row"><span class="spinner"><span class="ring"></span><span class="arc"></span></span>
      <div><h3 id="loading-title"></h3><p>보통 3~5초 걸려요</p></div></div>
    <div class="skeleton"><i></i><i></i><i></i></div>
    <p class="note">물 주기 · 물 양 · 최소 햇빛을 채우는 중이에요</p></div>`;
  $("loading-title").textContent = `AI가 ${name}${hasBatchim(name) ? "을" : "를"} 찾고 있어요`;
}

function renderFound(sp, fromDb) {
  current = sp;
  if (fromDb) setFlow({ text: "DB에서 먼저 찾기", cls: "on-sun" }, { text: "없으면 AI에게", cls: "dim" });
  else setFlow({ text: "DB에서 먼저 찾기" }, { text: "없으면 AI에게", cls: "on-berry" });
  $("existing").style.display = fromDb ? "none" : "";
  $("result").innerHTML = resultCard(sp, fromDb);
  fillSpeciesText(sp);
}

function renderNotFound(message) {
  current = null;
  setFlow({ text: "DB에 없었어요", cls: "muted" }, { text: "AI도 못 찾았어요", cls: "on-clay" });
  $("existing").style.display = "none";
  $("result").innerHTML = `<div class="card result">
    <div class="empty-head"><span class="q">?</span>
      <div><h3>AI도 찾지 못했어요</h3><p id="nf-msg"></p></div></div>
    <div class="actions"><button class="btn" data-act="retry">다시 찾기</button><button class="btn paper" data-act="manual">직접 입력하기</button></div>
  </div>`;
  $("nf-msg").textContent = message || "이름을 다시 확인하거나 직접 입력해 주세요";
}

async function search() {
  const kw = $("keyword").value.trim();
  if (!kw) { showToast("식물 이름을 입력해 주세요"); $("keyword").focus(); return; }
  const seq = ++searchSeq;
  const btn = $("search-btn");
  btn.disabled = true; btn.textContent = "찾는 중";
  try {
    // 1) DB 먼저 찾기
    const found = await API.species(kw);
    if (seq !== searchSeq) return;
    if (found.length) { renderFound(found.find((s) => s.plantName === kw) || found[0], true); return; }

    // 2) 없으면 AI에게
    renderLoading(kw);
    try {
      const ai = await API.aiLookup(kw);
      if (seq !== searchSeq) return;
      renderFound(ai, false);
    } catch (e) {
      if (seq !== searchSeq) return;
      renderNotFound(e.status === 400 || e.status === 502 ? e.message : "AI를 불러오지 못했어요. 잠시 뒤에 다시 시도해 주세요");
    }
  } catch (e) {
    showToast(e.message);
  } finally {
    if (seq === searchSeq) { btn.disabled = false; btn.textContent = "찾기"; }
  }
}

$("search-form").addEventListener("submit", (e) => { e.preventDefault(); search(); });

// "이 정보로 등록": 아직 저장 전인 AI 결과면 먼저 종을 저장(POST /api/species)하고 직접 입력 탭으로 넘어간다
async function useCurrent(btn) {
  let sp = current;
  if (document.getElementById("e-water")) {                // 고치는 중이면 값 검사 후 반영
    const w = Number($("e-water").value), s = Number($("e-size").value);
    if (!(w >= 1 && w <= 60)) return showToast("물 주기는 1~60일로 입력해 주세요");
    if (!(s >= 1)) return showToast("물 양은 1ml 이상으로 입력해 주세요");
    sp = { ...sp, water: w, waterSize: s, sunlight: $("e-sun").value };
  }
  btn.disabled = true;
  try {
    if (!sp.speciesId) {
      try {
        const saved = await API.addSpecies({ plantName: sp.plantName, scientific: sp.scientific, water: sp.water, waterSize: sp.waterSize, sunlight: sp.sunlight, source: "AI" });
        sp = { ...sp, speciesId: saved.speciesId };
      } catch (e) {
        if (e.status !== 409) throw e;                     // 같은 이름이 이미 있으면 그 종을 쓴다
        sp = (await API.species(sp.plantName)).find((s) => s.plantName === sp.plantName);
      }
    }
    speciesList = await API.species();
    fillSpeciesSelect(sp.speciesId);
    renderLocations(); renderTip();
    showTab("manual");
    showToast(`${sp.plantName} 정보를 채웠어요. 별명과 위치를 정해 주세요`);
  } catch (e) {
    showToast(e.message);
  } finally { btn.disabled = false; }
}

$("result").addEventListener("click", (e) => {
  const btn = e.target.closest("[data-act]");
  if (!btn) return;
  const act = btn.dataset.act;
  if (act === "use") useCurrent(btn);
  else if (act === "edit") { $("result").innerHTML = resultCard(current, false, true); fillSpeciesText(current); }
  else if (act === "cancel-edit") renderFound(current, false);
  else if (act === "retry") { $("keyword").focus(); $("keyword").select(); }
  else if (act === "manual") showTab("manual");
});

$("chips").addEventListener("click", (e) => {
  const chip = e.target.closest(".chip[data-name]");
  if (!chip) return;
  $("keyword").value = chip.dataset.name;
  search();
});

// ---------------- 직접 입력 ----------------
function fillSpeciesSelect(selectedId) {
  const sel = $("f-species");
  sel.innerHTML = "";
  if (!speciesList.length) {
    const o = document.createElement("option"); o.value = ""; o.textContent = "저장된 식물 종이 없어요 (AI로 찾기에서 추가)";
    sel.appendChild(o); return;
  }
  speciesList.forEach((s) => {
    const o = document.createElement("option");
    o.value = s.speciesId; o.textContent = s.plantName;
    if (s.speciesId === selectedId) o.selected = true;
    sel.appendChild(o);
  });
}

function selectedSpecies() { return speciesList.find((s) => String(s.speciesId) === $("f-species").value) || null; }

function renderLocations() {
  const box = $("locations");
  box.innerHTML = "";
  locations.forEach((l) => {
    const b = document.createElement("button");
    b.type = "button"; b.className = "chip loc-chip" + (l.locationId === selectedLocationId ? " selected" : "");
    b.dataset.id = l.locationId;
    b.innerHTML = `<img src="assets/icons/${lightIcon(l.lightLocation)}.svg" width="16" height="16" alt="">`;
    b.appendChild(document.createTextNode(`${l.locationName} · ${l.lightLocation}`));
    box.appendChild(b);
  });
  box.insertAdjacentHTML("beforeend", `<button type="button" class="chip loc-chip add" data-add="1"><img src="assets/icons/plus-dash-14.svg" width="14" height="14" alt="">위치 추가</button>`);
}

function renderTip() {
  const sp = selectedSpecies();
  const loc = locations.find((l) => l.locationId === selectedLocationId);
  if (!sp || !loc) { $("tip").style.display = "none"; return; }
  $("tip").style.display = "";
  const ok = LIGHT_RANK[loc.lightLocation] >= LIGHT_RANK[sp.sunlight];
  $("tip").innerHTML = `<span class="circle"><img src="assets/icons/half-tip.svg" width="17" height="17" alt=""></span><p></p>`;
  $("tip").querySelector("p").textContent =
    `${sp.plantName}의 최소 햇빛은 ${sp.sunlight}예요. ${loc.locationName}(${loc.lightLocation})${ok ? "이면 딱 맞아요!" : "에서는 빛이 부족할 수 있어요."}`;
}

// 위치 추가: 이름과 햇빛을 입력받는 작은 창
function addLocationDialog() {
  return new Promise((resolve) => {
    let light = "반양지";
    const back = document.createElement("div");
    back.className = "dialog-back";
    back.innerHTML = `<div class="dialog" role="dialog" aria-modal="true">
      <h3>새 위치 추가</h3>
      <div class="field" style="margin-top:12px"><label for="nl-name">위치 이름</label><input id="nl-name" type="text" maxlength="50" placeholder="예: 작업실 책상"></div>
      <div class="choice" style="display:flex;gap:8px;margin-top:12px"></div>
      <div class="actions"><button class="btn paper" data-act="cancel" style="border:1.5px solid var(--ink-line)">취소</button><button class="btn" data-act="ok">추가</button></div></div>`;
    const choice = back.querySelector(".choice");
    const paint = () => { choice.innerHTML = ["양지", "반양지", "음지"].map((l) => `<button type="button" class="chip${l === light ? " selected" : ""}" data-light="${l}" style="cursor:pointer;${l === light ? "border-color:var(--ink-main);color:var(--ink-main)" : ""}">${l}</button>`).join(""); };
    paint();
    back.addEventListener("click", (e) => {
      const l = e.target.closest("[data-light]");
      if (l) { light = l.dataset.light; paint(); return; }
      const act = e.target.dataset.act;
      if (act === "ok") { back.remove(); resolve({ locationName: back.querySelector("#nl-name").value.trim(), lightLocation: light }); }
      else if (act === "cancel" || e.target === back) { back.remove(); resolve(null); }
    });
    document.body.appendChild(back);
    back.querySelector("#nl-name").focus();
  });
}

$("locations").addEventListener("click", async (e) => {
  if (e.target.closest("[data-add]")) {
    const v = await addLocationDialog();
    if (!v) return;
    if (!v.locationName) return showToast("위치 이름을 입력해 주세요");
    try {
      const r = await API.addLocation(v);
      locations = await API.locations();
      selectedLocationId = r.locationId;
      renderLocations(); renderTip();
      showToast(`${v.locationName}을(를) 추가했어요`);
    } catch (err) { showToast(err.message); }
    return;
  }
  const chip = e.target.closest(".loc-chip[data-id]");
  if (!chip) return;
  selectedLocationId = Number(chip.dataset.id);
  renderLocations(); renderTip();
});
$("f-species").addEventListener("change", renderTip);

$("submit-btn").addEventListener("click", async () => {
  const sp = selectedSpecies();
  const nickname = $("f-nickname").value.trim(), area = $("f-area").value.trim(), start = $("f-start").value;
  if (!sp) return showToast("식물 종을 먼저 정해 주세요 (AI로 찾기에서 추가할 수 있어요)");
  if (!nickname) return showToast("별명을 입력해 주세요");
  if (!area) return showToast("지역을 입력해 주세요");
  if (!start) return showToast("키우기 시작한 날을 골라 주세요");
  if (start > todayStr()) return showToast("시작한 날은 오늘 이후일 수 없어요");
  if (!selectedLocationId) return showToast("둘 곳을 골라 주세요");

  const btn = $("submit-btn");
  btn.disabled = true;
  try {
    const r = await API.addPlant({
      speciesId: sp.speciesId, locationId: selectedLocationId, area, nickname, startDate: start,
      memo: $("f-memo").value.trim(),
    });
    showToast(`${nickname}${hasBatchim(nickname) ? "을" : "를"} 정원에 추가했어요`);
    setTimeout(() => (location.href = `plant-detail.html?id=${r.plantId}`), 800);
  } catch (e) {
    showToast(e.message);
    btn.disabled = false;
  }
});

// ---------------- 시작 ----------------
async function init() {
  document.querySelectorAll(".seg").forEach((b) => b.addEventListener("click", () => showTab(b.dataset.tab)));
  $("f-start").value = todayStr();
  $("f-start").max = todayStr();
  renderIdle();
  try {
    [speciesList, locations] = await Promise.all([API.species(), API.locations()]);
  } catch (e) {
    showToast(e.message);
  }
  if (locations.length) selectedLocationId = locations[0].locationId;
  fillSpeciesSelect(speciesList.length ? speciesList[0].speciesId : null);
  renderIdle();
  renderLocations();
  renderTip();
}
init();
