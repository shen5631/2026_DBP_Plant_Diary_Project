/* 관리 기록 (care.html): 물주기 기록 / 기록 이력 / 위치 관리 - API 연동
   GET /api/plants, GET /api/plants/{id}/waters, POST /api/plants/{id}/waters, GET·POST /api/locations */

const TITLES = { water: "물주기 기록", history: "기록 이력", location: "위치 관리" };
let view = TITLES[location.hash.slice(1)] ? location.hash.slice(1) : "water";

let plants = [];                          // 내 식물 (목록 + 상세)
let locations = [];                       // 위치
let watersCache = {};                     // { plantId: 물주기 이력(최신순) }
let loaded = false;

// 물주기 기록 화면 상태
let pickedId = null;                      // 누구에게 줄까요?
let amount = 150;
let waterDate = todayStr();
let lastResult = null;                    // 방금 기록한 결과(과습 경고)
// 기록 이력 화면 상태
let filterId = "all";
// 위치 관리 화면 상태
let newLight = "반양지";

const $view = document.getElementById("view");
const plantOf = (id) => plants.find((p) => p.plantId === id);

// ---------------- 데이터 ----------------
async function loadBase() {
  [plants, locations] = await Promise.all([loadGarden(), API.locations()]);
  loaded = true;
  if (!plantOf(pickedId)) pickedId = plants.length ? plants[0].plantId : null;
  if (pickedId) amount = plantOf(pickedId).waterSize;
}

async function loadWaters(ids) {
  const need = ids.filter((id) => !watersCache[id]);
  const results = await Promise.all(need.map((id) => API.waters(id)));
  need.forEach((id, i) => (watersCache[id] = results[i]));
}

/* ---------------- 물주기 기록 ---------------- */
function renderWater() {
  if (!plants.length) { $view.innerHTML = `<div class="card empty-note">먼저 식물을 등록해 주세요 🌱<div style="margin-top:12px"><a class="btn" href="plant-add.html">식물 등록하기</a></div></div>`; return; }
  const p = plantOf(pickedId);
  const logs = watersCache[pickedId] || [];
  const sinceLast = logs.length ? daysBetween(logs[0].waterDate) : null;
  const quick = [100, 150, 200, 300].map((ml) => `<button type="button" class="chip${amount === ml ? " selected" : ""}" data-quick="${ml}">${ml}ml</button>`).join("");
  const dateText = waterDate === todayStr() ? `오늘 · ${formatMonthDay(waterDate)}` : formatMonthDay(waterDate);

  const warn = lastResult && lastResult.warning;
  const hint = warn
    ? `<div class="card hint warn"><span class="circle">${icon("alert-16", 16)}</span><p id="hint-text"></p></div>`
    : `<div class="card hint"><span class="circle">${icon("drop-17", 17)}</span>
        <p>권장 물주기는 ${p.water}일마다 ${p.waterSize}ml예요. ${sinceLast === null ? "아직 물 준 기록이 없어요." : `마지막으로 준 지 ${sinceLast}일 됐어요!`}</p></div>`;

  $view.innerHTML = `
    <section class="who">
      <div class="section-title"><h2>누구에게 줄까요?</h2></div>
      <div class="switcher">${plantPickerHtml(plants, pickedId)}</div>
    </section>

    <section class="card amount-card">
      <h2>얼마나 줬나요?</h2>
      <div class="stepper">
        <button type="button" class="round-btn" data-step="-10" aria-label="10ml 줄이기">${icon("minus-20", 20)}</button>
        <div class="amount"><input id="amount" type="number" min="1" max="5000" value="${amount}" aria-label="물 양(ml)"><span>ml</span></div>
        <button type="button" class="round-btn" data-step="10" aria-label="10ml 늘리기">${icon("plus-ink-20", 20)}</button>
      </div>
      <div class="quick">${quick}</div>
      <label class="date-row">${icon("cal-18", 18)}<span class="txt">${dateText}</span><span class="change">바꾸기</span>
        <input id="date" type="date" value="${waterDate}" max="${todayStr()}" min="${p.startDate}" aria-label="물 준 날짜"></label>
    </section>

    ${hint}
    <button type="button" id="water-btn" class="btn full">물 줬어요!</button>`;
  if (warn) document.getElementById("hint-text").textContent = lastResult.warningMessage;
}

async function recordWater() {
  const p = plantOf(pickedId);
  const ml = Number($view.querySelector("#amount").value);
  if (!(ml >= 1)) return showToast("물 양은 1ml 이상으로 입력해 주세요");
  if (waterDate > todayStr()) return showToast("물 준 날짜는 오늘 이후일 수 없어요");
  if (waterDate < p.startDate) return showToast("키우기 시작한 날보다 이전에는 물을 줄 수 없어요");

  const btn = document.getElementById("water-btn");
  btn.disabled = true;
  try {
    lastResult = await API.addWater(pickedId, { waterDate, waterMl: ml });     // { logId, warning, warningMessage }
    showToast(lastResult.warning ? "기록했어요 (과습 주의!)" : `${p.nickname}에게 물을 줬어요 (${ml}ml)`);
    amount = ml;
    delete watersCache[pickedId];
    await loadWaters([pickedId]);
    plants = await loadGarden();
    renderWater();
  } catch (e) {
    showToast(e.message);
    btn.disabled = false;
  }
}

/* ---------------- 기록 이력 ---------------- */
function renderHistory() {
  if (!plants.length) { $view.innerHTML = `<div class="card empty-note">식물을 등록하면 물주기 기록이 여기에 쌓여요</div>`; return; }
  const chips = [`<button type="button" class="chip${filterId === "all" ? " selected" : ""}" data-filter="all">전체</button>`]
    .concat(plants.map((p) => `<button type="button" class="chip${filterId === p.plantId ? " selected" : ""}" data-filter="${p.plantId}">${p.nickname}</button>`)).join("");

  const targets = filterId === "all" ? plants : [plantOf(filterId)];

  // 과습 경고: 평균 간격이 물 주기의 절반보다 짧은 식물 중 가장 심한 식물
  let worst = null;
  targets.forEach((p) => {
    const gap = avgWaterGap(watersCache[p.plantId]);
    if (gap !== null && gap * 2 < p.water && (!worst || gap / p.water < worst.gap / worst.cycle)) worst = { p, gap, cycle: p.water };
  });
  const warning = worst ? `
    <section class="card warning-card">
      <div class="top">${avatarHtml(worst.p, 44, 36, 40, 2)}
        <div><b>${worst.p.nickname}${ga(worst.p.nickname)} 물을 너무 자주 마셔요</b><span class="sub">권장 ${worst.cycle}일마다 · 최근 평균 ${worst.gap}일마다</span></div></div>
      <p>뿌리가 썩을 수 있어요! 흙이 다 마르면 주세요</p>
    </section>` : "";

  // 선택한 식물들의 모든 기록 (최신순)
  const rows = [];
  targets.forEach((p) => (watersCache[p.plantId] || []).forEach((l) => rows.push({ ...l, plant: p })));
  rows.sort((a, b) => (a.waterDate < b.waterDate ? 1 : a.waterDate > b.waterDate ? -1 : b.logId - a.logId));

  // 이번 달 요약
  const month = todayStr().slice(0, 7);
  const thisMonth = rows.filter((r) => r.waterDate.startsWith(month));
  const avg = thisMonth.length ? Math.round(thisMonth.reduce((a, r) => a + r.waterMl, 0) / thisMonth.length) : 0;
  const counts = {};
  thisMonth.forEach((r) => (counts[r.plant.nickname] = (counts[r.plant.nickname] || 0) + 1));
  const top = Object.entries(counts).sort((a, b) => b[1] - a[1])[0];

  // 날짜별 묶음
  const byDay = {};
  rows.forEach((r) => (byDay[r.waterDate] = byDay[r.waterDate] || []).push(r));
  const days = Object.keys(byDay).sort().reverse().map((d) => `
    <section class="day">
      <div class="day-label">${formatMonthDay(d)}${d === todayStr() ? " · 오늘" : ""}</div>
      <div class="card list-card">${byDay[d].map((r) => `
        <div class="log-row">${avatarHtml(r.plant, 40, 33, 36, 3)}
          <div class="info"><b class="t-nick"></b><span class="t-species"></span></div>
          ${icon("drop-16", 16)}<span class="ml">${r.waterMl}ml</span></div>`).join("")}</div>
    </section>`).join("");

  $view.innerHTML = `
    <div class="filter">${chips}</div>
    ${warning}
    <div class="sum-row">
      <div class="sum"><b>${thisMonth.length}회</b><span>이번 달 물주기</span></div>
      <div class="sum"><b>${avg}ml</b><span>평균 물 양</span></div>
      <div class="sum"><b>${top ? top[0] : "-"}</b><span>가장 자주</span></div>
    </div>
    ${days || `<div class="card empty-note">아직 물주기 기록이 없어요</div>`}`;

  // 식물 이름은 사용자가 쓴 글이라 textContent로 넣는다
  const order = Object.keys(byDay).sort().reverse().flatMap((d) => byDay[d]);
  $view.querySelectorAll(".log-row").forEach((el, i) => {
    el.querySelector(".t-nick").textContent = order[i].plant.nickname;
    el.querySelector(".t-species").textContent = order[i].plant.speciesName;
  });
}

/* ---------------- 위치 관리 ---------------- */
const LIGHT_STYLE = {
  "양지":   { bg: "bg-sun-soft",   icon: "sun-16",       big: "sun-24" },
  "반양지": { bg: "bg-clay-soft",  icon: "half-16-clay", big: "half-24" },
  "음지":   { bg: "bg-berry-soft", icon: "moon-16",      big: "moon-24" },
};

function renderLocation() {
  const legend = ["양지", "반양지", "음지"].map((l) =>
    `<span class="${LIGHT_STYLE[l].bg}">${icon(LIGHT_STYLE[l].icon, 16)}${l}</span>`).join("");

  const list = locations.map((loc) => {
    const here = plants.filter((p) => p.locationId === loc.locationId);
    const st = LIGHT_STYLE[loc.lightLocation];
    return `<div class="card loc-item">
      <span class="blob ${st.bg}">${icon(st.big, 24)}</span>
      <div class="info"><b class="t-loc"></b><span>${loc.lightLocation} · 식물 ${here.length}개</span></div>
      ${here.length ? `<div class="stack">${here.slice(0, 4).map((p) => avatarHtml(p, 34, 28, 31, 1)).join("")}</div>` : ""}
    </div>`;
  }).join("");

  const choice = ["양지", "반양지", "음지"].map((l) =>
    `<button type="button" class="chip${newLight === l ? " selected" : ""}" data-light="${l}">${l}</button>`).join("");

  $view.innerHTML = `
    <div class="legend">${legend}</div>
    <div class="loc-list">${list || `<div class="card empty-note">등록된 위치가 없어요</div>`}</div>
    <section class="add-loc">
      <h2>새 위치 추가</h2>
      <div class="field"><label for="loc-name">위치 이름</label><input id="loc-name" type="text" maxlength="50" placeholder="예: 작업실 책상"></div>
      <div class="choice">${choice}</div>
      <button type="button" id="loc-add" class="btn paper full">추가하기</button>
    </section>`;
  $view.querySelectorAll(".t-loc").forEach((el, i) => (el.textContent = locations[i].locationName));
}

async function addLocation() {
  const name = document.getElementById("loc-name").value.trim();
  if (!name) return showToast("위치 이름을 입력해 주세요");
  if (name.length > 50) return showToast("위치 이름은 50자 이하로 입력해 주세요");
  try {
    await API.addLocation({ locationName: name, lightLocation: newLight });
    locations = await API.locations();
    showToast(`${name}${hasBatchim(name) ? "을" : "를"} 추가했어요`);
    renderLocation();
  } catch (e) { showToast(e.message); }
}

/* ---------------- 공통 ---------------- */
async function render() {
  document.getElementById("title").textContent = TITLES[view];
  document.querySelectorAll(".subnav .seg").forEach((b) => b.classList.toggle("active", b.dataset.view === view));
  try {
    if (!loaded) { showLoading($view); await loadBase(); }
    if (view === "water" && pickedId) { await loadWaters([pickedId]); renderWater(); }
    else if (view === "history") { showLoading($view); await loadWaters(plants.map((p) => p.plantId)); renderHistory(); }
    else if (view === "location") renderLocation();
    else renderWater();
  } catch (e) {
    showError($view, e, render);
  }
}

document.addEventListener("click", async (e) => {
  const t = e.target;
  const seg = t.closest(".subnav .seg");
  if (seg) { view = seg.dataset.view; history.replaceState(null, "", "#" + view); lastResult = null; render(); return; }

  const pick = t.closest("[data-pick]");
  if (pick) {
    pickedId = Number(pick.dataset.pick); amount = plantOf(pickedId).waterSize; lastResult = null; waterDate = todayStr();
    try { await loadWaters([pickedId]); } catch (err) { showToast(err.message); }
    renderWater(); return;
  }

  const step = t.closest("[data-step]");
  if (step) { amount = Math.max(1, (Number($view.querySelector("#amount").value) || 0) + Number(step.dataset.step)); renderWater(); return; }

  const quick = t.closest("[data-quick]");
  if (quick) { amount = Number(quick.dataset.quick); renderWater(); return; }

  if (t.closest("#water-btn")) { recordWater(); return; }

  const f = t.closest("[data-filter]");
  if (f) { filterId = f.dataset.filter === "all" ? "all" : Number(f.dataset.filter); renderHistory(); return; }

  const light = t.closest("[data-light]");
  if (light) { const nm = document.getElementById("loc-name").value; newLight = light.dataset.light; renderLocation(); document.getElementById("loc-name").value = nm; return; }

  if (t.closest("#loc-add")) addLocation();
});

document.addEventListener("change", (e) => {
  if (e.target.id === "date") { waterDate = e.target.value || todayStr(); renderWater(); }
  if (e.target.id === "amount") { amount = Math.max(1, Number(e.target.value) || 1); }
});

window.addEventListener("hashchange", () => {
  const h = location.hash.slice(1);
  if (TITLES[h]) { view = h; render(); }
});

render();
