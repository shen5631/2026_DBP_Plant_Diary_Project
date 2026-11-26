/* 통계 (stats.html) - API로 받은 식물·물주기·질병 기록·위치로 계산해서 보여준다
   GET /api/plants, GET /api/plants/{id}/waters, GET /api/plants/{id}/diseases, GET /api/locations */

const monthKey = todayStr().slice(0, 7);                    // 이번 달 (yyyy-MM)
const monthNum = Number(monthKey.slice(5));
const $content = document.getElementById("content");

function render({ plants, locations, waters, diseaseLogs }) {
  const inMonth = (list) => list.filter((l) => l.waterDate.startsWith(monthKey)).length;

  // ---- 요약 4칸 ----
  const waterCount = plants.reduce((n, p) => n + inMonth(waters[p.plantId]), 0);
  const sickCount = plants.filter((p) => diseaseLogs[p.plantId].some((l) => !l.resolved)).length;
  const mismatch = plants.filter((p) => LIGHT_RANK[p.lightLocation] < LIGHT_RANK[p.sunlight]);

  // ---- 위치별 물주기 (이번 달) ----
  const byLoc = locations.map((loc) => {
    const here = plants.filter((p) => p.locationId === loc.locationId);
    return { name: loc.locationName, count: here.reduce((n, p) => n + inMonth(waters[p.plantId]), 0), hasPlant: here.length > 0 };
  }).filter((x) => x.hasPlant).sort((a, b) => b.count - a.count).slice(0, 6);
  const max = Math.max(1, ...byLoc.map((x) => x.count));
  const busiest = byLoc[0] && byLoc[0].count > 0 ? byLoc[0] : null;

  // ---- 질병 TOP 3 (모든 기록) ----
  const counts = {};
  plants.forEach((p) => diseaseLogs[p.plantId].forEach((l) => (counts[l.diseaseName] = (counts[l.diseaseName] || 0) + 1)));
  const top = Object.entries(counts).sort((a, b) => b[1] - a[1]).slice(0, 3);
  const podium = [[1, top[1]], [0, top[0]], [2, top[2]]]       // 2등 - 1등 - 3등 순서로 배치
    .filter(([, t]) => t)
    .map(([i, t]) => `<div class="rank r${i + 1}"><b class="t-name"></b><span>${t[1]}회</span><div class="block">${i + 1}</div></div>`).join("");

  // ---- 빛 조건 점검 ----
  const lightIconOf = { "양지": "sun-14", "반양지": "half-16-clay", "음지": "moon-14" };
  const lightBg = { "양지": "bg-sun-soft", "반양지": "bg-clay-soft", "음지": "bg-berry-soft" };
  const mismatchRows = mismatch.map((p) => `<div class="mismatch">${avatarHtml(p, 42, 35, 38, 2)}
      <div class="info"><b class="t-line"></b>
        <div class="compare">
          <span class="light-pill ${lightBg[p.sunlight]}">${icon(lightIconOf[p.sunlight], 14)}필요 ${p.sunlight}</span>
          ${icon("chev", 14)}
          <span class="light-pill ${lightBg[p.lightLocation]}">${icon(lightIconOf[p.lightLocation], 14)}<span class="t-loc"></span></span>
        </div></div></div>`).join("");

  $content.innerHTML = `
    <header class="stats-head">
      <div class="t"><span class="kicker">이번 달 우리 정원은?</span><h1>정원 통계</h1></div>
      <span class="month-pill">${monthNum}월${icon("down-16", 16)}</span>
    </header>

    <div class="tiles">
      <div class="tile">${icon("garden-22", 22)}<b>${plants.length}</b><span>키우는 식물</span></div>
      <div class="tile">${icon("drop-stat", 22)}<b>${waterCount}회</b><span>이번 달 물주기</span></div>
      <div class="tile">${icon("heart-22-clay", 22)}<b>${sickCount}</b><span>아픈 식물</span></div>
      <div class="tile">${icon("sun", 22)}<b>${mismatch.length}</b><span>빛이 안 맞는 식물</span></div>
    </div>

    <section class="card panel">
      <div class="section-title"><h2>위치별 물주기</h2>${busiest ? `<span class="sub" id="busiest"></span>` : ""}</div>
      ${byLoc.map((x, i) => `
        <div class="bar-row"><span class="name"></span>
          <div class="track">${x.count ? `<div class="value${i === 0 ? " top" : ""}" style="width:${Math.max(6, Math.round(x.count / max * 100))}%"></div>` : ""}</div>
          <span class="count">${x.count}회</span></div>`).join("") || `<p class="foot">아직 기록이 없어요</p>`}
    </section>

    <section class="card panel">
      <div class="section-title"><h2>질병 TOP 3</h2><span class="sub">조심해요!</span></div>
      ${podium ? `<div class="podium">${podium}</div>` : `<p class="foot">아직 질병 기록이 없어요</p>`}
    </section>

    <section class="card panel">
      <div class="section-title"><h2>빛 조건 점검</h2><span class="sub">자리를 바꿔줄까요?</span></div>
      ${mismatchRows || `<p class="foot">모든 식물이 알맞은 빛을 받고 있어요 ☀️</p>`}
      ${mismatchRows ? `<p class="foot">필요한 빛보다 어두운 곳에 있는 식물만 보여줘요</p>` : ""}
    </section>`;

  // 위치·식물·질병 이름은 사용자가 쓴 글이라 textContent로 넣는다
  if (busiest) document.getElementById("busiest").textContent = `${busiest.name}${ga(busiest.name)} 제일 바빠요`;
  $content.querySelectorAll(".bar-row .name").forEach((el, i) => (el.textContent = byLoc[i].name));
  const topOrder = [top[1], top[0], top[2]].filter(Boolean);
  $content.querySelectorAll(".rank .t-name").forEach((el, i) => (el.textContent = topOrder[i][0]));
  $content.querySelectorAll(".mismatch").forEach((el, i) => {
    el.querySelector(".t-line").textContent = `${mismatch[i].nickname} · ${mismatch[i].speciesName}`;
    el.querySelector(".t-loc").textContent = `지금 ${mismatch[i].locationName} · ${mismatch[i].lightLocation}`;
  });
}

async function load() {
  showLoading($content);
  try {
    const [plants, locations] = await Promise.all([loadGarden(), API.locations()]);
    const [waterLists, logLists] = await Promise.all([
      Promise.all(plants.map((p) => API.waters(p.plantId))),
      Promise.all(plants.map((p) => API.diseaseLogs(p.plantId))),
    ]);
    const waters = {}, diseaseLogs = {};
    plants.forEach((p, i) => { waters[p.plantId] = waterLists[i]; diseaseLogs[p.plantId] = logLists[i]; });
    render({ plants, locations, waters, diseaseLogs });
  } catch (e) {
    showError($content, e, load);
  }
}

load();
