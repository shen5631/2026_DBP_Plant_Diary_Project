/* 식물 상세 (plant-detail.html) - API 연동
   GET /api/plants/{id}, GET /api/plants/{id}/growth, GET /api/plants/{id}/waters?limit=3, DELETE /api/plants/{id} */

const plantId = Number(getParam("id"));
const $content = document.getElementById("content");
let plant = null;

// 성장 단계 카드: 서버(plant_img)가 비어 있으면 기본 단계로 대신 보여준다
function stageCards(growth) {
  const stages = growth.stages && growth.stages.length
    ? growth.stages
    : STAGES.map((s) => ({ imgName: s.name, imgDay: s.day, imgPath: null, reached: s.day <= growth.daysGrown }));

  return stages.map((s, i) => {
    const next = stages[i + 1];
    const range = next ? `${s.imgDay}~${next.imgDay - 1}일` : `${s.imgDay}일~`;
    const fallback = (STAGES.find((x) => x.name === s.imgName) || STAGES[Math.min(i, STAGES.length - 1)]).img;
    const src = s.imgPath ? s.imgPath.replace(/^\//, "") : fallback;
    return `<div class="stage-card${s.reached ? "" : " locked"}">
      <span class="plant-img" style="width:56px;height:62px"><img src="${src}" alt="${s.imgName}"></span>
      <b>${s.imgName}</b><span>${range}</span></div>`;
  }).join("");
}

function render(d, growth, waters) {
  const sp = d.species, loc = d.location;
  const stageName = (growth.current && growth.current.imgName) || STAGES[stageIdxOf(d)].name;

  const waterRows = waters.length
    ? waters.map((w) => `
      <div class="water-row">
        <span class="circle">${icon("drop-16", 16)}</span>
        <span class="date">${formatMonthDay(w.waterDate)}</span>
        <span class="ml">${w.waterMl}ml</span>
      </div>`).join("")
    : `<div class="empty-note">아직 물주기 기록이 없어요</div>`;

  $content.innerHTML = `
    <section class="card profile">
      ${plantImgOf(d, 136, 150)}
      <div class="p-info">
        <span class="tag">${stageName}기 · ${d.daysGrown}일째</span>
        <span class="nick">${d.nickname}</span>
        <span class="species">${sp.plantName}</span>
        <span class="sci">${sp.scientific || ""}</span>
      </div>
    </section>

    <section class="section">
      <div class="section-title"><h2>성장 앨범</h2><span class="sub">키운 일수에 맞춰 모습이 바뀌어요</span></div>
      <div class="stages">${stageCards(growth)}</div>
    </section>

    <section class="card list-card">
      <div class="row"><span class="label">물주기</span><span class="value">${sp.water}일마다 · ${sp.waterSize}ml</span></div>
      <div class="row"><span class="label">최소 햇빛</span><span class="value">${sp.sunlight}</span></div>
      <div class="row"><span class="label">위치</span><span class="value">${loc.locationName} (${loc.lightLocation})</span></div>
      <div class="row"><span class="label">지역</span><span class="value">${d.area}</span></div>
      <div class="row"><span class="label">키우기 시작</span><span class="value">${formatDate(d.startDate)}</span></div>
    </section>

    ${d.memo ? `<section class="memo"><span class="tit">메모</span><p>${escapeHtml(d.memo)}</p></section>` : ""}

    <section class="section">
      <div class="section-title"><h2>최근 물주기</h2></div>
      <div class="card list-card tight">${waterRows}</div>
    </section>

    <section class="delete-box">
      <button class="btn cream" id="delete-btn">이 식물 삭제하기</button>
      <p>물주기·질병 기록도 함께 지워져요</p>
    </section>`;
}

async function load() {
  if (!plantId) { location.replace("index.html"); return; }
  showLoading($content);
  try {
    const [d, growth, waters] = await Promise.all([API.plant(plantId), API.growth(plantId), API.waters(plantId, 3)]);
    plant = d;
    render(d, growth, waters);
  } catch (e) {
    showError($content, e, load);
  }
}

document.addEventListener("click", async (e) => {
  if (!e.target.closest("#delete-btn")) return;
  const ok = await confirmDialog({
    title: `${plant.nickname}${hasBatchim(plant.nickname) ? "을" : "를"} 삭제할까요?`,
    text: "물주기·질병 기록도 함께 지워져요. 되돌릴 수 없어요.",
    okLabel: "삭제",
  });
  if (!ok) return;
  try {
    await API.deletePlant(plant.plantId);
    showToast("삭제했어요");
    setTimeout(() => (location.href = "index.html"), 700);
  } catch (err) { showToast(err.message); }
});

load();
