/* =========================================================
   공통 기능: 하단 탭바, 토스트, 확인 창, 식물 데이터 불러오기, 화면 조각
   (config.js, api.js 다음에 불러온다)
   ========================================================= */

// 내 식물 전체: 목록(GET /plants)에 상세(GET /plants/{id})의 종·위치 정보를 합친다
async function loadGarden() {
  const list = await API.plants();
  const details = await Promise.all(list.map((p) => API.plant(p.plantId)));
  return list.map((p, i) => {
    const d = details[i];
    return {
      ...p,
      startDate: d.startDate, memo: d.memo,
      speciesId: d.species.speciesId, scientific: d.species.scientific,
      water: d.species.water, waterSize: d.species.waterSize, sunlight: d.species.sunlight, source: d.species.source,
      locationId: d.location.locationId, lightLocation: d.location.lightLocation,
    };
  });
}

function showLoading(el, text = "불러오는 중이에요…") {
  el.innerHTML = `<div class="card empty-note">${text}</div>`;
}
function showError(el, err, retry) {
  el.innerHTML = `<div class="card empty-note">${err.message || "문제가 생겼어요"}
    ${retry ? `<div style="margin-top:12px"><button type="button" class="btn" data-retry="1">다시 시도</button></div>` : ""}</div>`;
  if (retry) el.querySelector("[data-retry]").addEventListener("click", retry);
}

function avatarColor(plantId) { return AVATAR_COLORS[(plantId - 1) % AVATAR_COLORS.length]; }

// 성장 단계 번호: 서버가 준 단계 이름이 있으면 그것을, 없으면 키운 일수로 정한다
function stageIdxOf(plant) {
  const byName = STAGES.findIndex((s) => s.name === plant.imgName);
  if (byName >= 0) return byName;
  let idx = 0;
  STAGES.forEach((s, i) => { if (s.day <= plant.daysGrown) idx = i; });
  return idx;
}

// 성장 이미지 주소: 서버(plant_img.img_path)가 주면 그것, 없으면 기본 이미지
function imgSrcOf(plant) {
  if (plant.imgPath) return plant.imgPath.replace(/^\//, "");      // "/assets/..." -> "assets/..."
  return STAGES[stageIdxOf(plant)].img;
}

function dDayText(d) { return d > 0 ? `D-${d}` : d === 0 ? "D-Day" : `D+${-d}`; }
function formatDate(str) { const [y, m, d] = str.split("-"); return `${y}.${m}.${d}`; }
function formatMonthDay(str) { const [, m, d] = str.split("-"); return `${Number(m)}월 ${Number(d)}일`; }

// 사용자·서버가 준 글을 HTML로 그릴 때 태그가 실행되지 않게 바꾼다
function escapeHtml(s) {
  return String(s ?? "").replace(/[&<>"']/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
}

// 받침이 있으면 "이", 없으면 "가" 에 쓰는 도우미
function hasBatchim(word) {
  const code = word.charCodeAt(word.length - 1) - 0xac00;
  return code >= 0 && code <= 11171 && code % 28 !== 0;
}
function ga(word) { return hasBatchim(word) ? "이" : "가"; }

// 물주기 평균 간격 (일). logs = 서버가 준 물주기 이력(최신순), 2건 미만이면 null
function avgWaterGap(logs) {
  if (!logs || logs.length < 2) return null;
  const gaps = [];
  for (let i = 0; i < logs.length - 1; i++) gaps.push(daysBetween(logs[i + 1].waterDate, new Date(logs[i].waterDate + "T00:00:00")));
  return Math.round(gaps.reduce((a, b) => a + b, 0) / gaps.length);
}

// 성장 단계 번호로 그리는 일러스트 (성장 앨범 등)
function plantImg(stageIdx, w, h, extra = "") {
  return `<span class="plant-img" style="width:${w}px;height:${h}px;${extra}"><img src="${STAGES[stageIdx].img}" alt="${STAGES[stageIdx].name}"></span>`;
}

function plantImgOf(plant, w, h, extra = "") {
  return `<span class="plant-img" style="width:${w}px;height:${h}px;${extra}"><img src="${imgSrcOf(plant)}" alt="${plant.nickname}"></span>`;
}

function icon(name, size) {
  return `<img src="assets/icons/${name}.svg" width="${size}" height="${size}" alt="">`;
}

function lightIcon(light) {
  return light === "양지" ? "sun-16" : light === "반양지" ? "half-16" : "moon-16";
}

// 식물 아바타 (동그란 배경 + 현재 성장 단계 이미지). size = 동그라미 지름
function avatarHtml(plant, size, imgW, imgH, pad) {
  const pos = pad === undefined ? "" : `left:${pad}px;top:${pad}px`;
  return `<span class="avatar bg-${avatarColor(plant.plantId)}" style="width:${size}px;height:${size}px">${plantImgOf(plant, imgW, imgH, pos)}</span>`;
}

// 식물 고르기 줄 (내 정원 위쪽 식물 선택과 같은 모양). 선택한 식물은 테두리와 굵은 글씨
function plantPickerHtml(plants, selectedId) {
  return plants.map((p) => {
    const sel = p.plantId === selectedId;
    return `<button type="button" class="switch${sel ? " selected" : ""}" data-pick="${p.plantId}" aria-label="${p.nickname} 선택">
      ${avatarHtml(p, 56, 45, 50, sel ? 4 : 6)}<span>${p.nickname}</span></button>`;
  }).join("");
}

const TABS = [
  { key: "garden",  label: "내 정원",   icon: "tab-garden", href: "index.html" },
  { key: "add",     label: "식물 등록", icon: "tab-add",    href: "plant-add.html" },
  { key: "care",    label: "관리 기록", icon: "tab-drop",   href: "care.html" },
  { key: "disease", label: "질병 관리", icon: "tab-heart",  href: "disease.html" },
];

function renderTabbar() {
  const nav = document.getElementById("tabbar");
  if (!nav) return;
  const active = nav.dataset.active;
  nav.className = "tabbar";
  nav.innerHTML = TABS.map((t) => {
    const on = t.key === active;
    return `<a class="tab${on ? " active" : ""}" href="${t.href}">
      <span class="tab-icon"><img src="assets/icons/${t.icon}${on ? "-on" : ""}.svg" width="20" height="20" alt=""></span>
      <span>${t.label}</span></a>`;
  }).join("");
}

let toastTimer;
function showToast(message) {
  let el = document.getElementById("toast");
  if (!el) {
    el = document.createElement("div");
    el.id = "toast";
    el.className = "toast";
    document.body.appendChild(el);
  }
  el.textContent = message;
  el.classList.add("show");
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => el.classList.remove("show"), 2600);
}

function confirmDialog({ title, text, okLabel = "확인", cancelLabel = "취소" }) {
  return new Promise((resolve) => {
    const back = document.createElement("div");
    back.className = "dialog-back";
    back.innerHTML = `<div class="dialog" role="dialog" aria-modal="true">
      <h3>${title}</h3>${text ? `<p>${text}</p>` : ""}
      <div class="actions">
        <button class="btn paper" data-act="cancel" style="border:1.5px solid var(--ink-line)">${cancelLabel}</button>
        <button class="btn" data-act="ok">${okLabel}</button>
      </div></div>`;
    back.addEventListener("click", (e) => {
      const act = e.target.dataset.act;
      if (act || e.target === back) { back.remove(); resolve(act === "ok"); }
    });
    document.body.appendChild(back);
  });
}

// 일부 웹 서버(특히 Windows의 python http.server)는 .svg 를 image/svg+xml 이 아닌 형식으로 내려줘서
// 브라우저가 이미지를 "깨진 그림"으로 보여준다. 그럴 때 파일 내용을 직접 읽어서 올바른 형식으로 다시 연결한다.
async function repairSvg(img) {
  if (img.dataset.svgFixed || !/\.svg(\?|#|$)/i.test(img.getAttribute("src") || "")) return;
  img.dataset.svgFixed = "1";
  try {
    const res = await fetch(img.getAttribute("src"));
    if (!res.ok) return;
    img.src = URL.createObjectURL(new Blob([await res.text()], { type: "image/svg+xml" }));
  } catch (e) { /* 파일이 없는 경우 등은 그대로 둔다 */ }
}
document.addEventListener("error", (e) => { if (e.target instanceof HTMLImageElement) repairSvg(e.target); }, true);
window.addEventListener("load", () => {                     // 스크립트가 늦게 읽혀서 놓친 이미지도 다시 확인
  document.querySelectorAll("img").forEach((img) => { if (img.complete && img.naturalWidth === 0) repairSvg(img); });
});

function getParam(name) { return new URLSearchParams(location.search).get(name); }

document.addEventListener("DOMContentLoaded", renderTabbar);
