/* =========================================================
   화면 설정값 (성장 단계 이미지, 아바타 색, 날짜 계산 도우미)
   데이터는 서버(API)에서 받고, 이 파일에는 화면에 필요한 상수만 둔다.
   ========================================================= */

// 성장 단계. 서버(plant_img)와 같은 이름·시작 일차를 쓴다.
//  - 서버가 imgPath를 내려주면 그 이미지를 쓰고, plant_img가 비어 있으면 아래 이미지로 대신 보여준다.
const STAGES = [
  { name: "새싹", day: 1,  range: "1~30일",  img: "assets/img/growth/새싹.svg" },
  { name: "떡잎", day: 31, range: "31~60일", img: "assets/img/growth/떡잎.svg" },
  { name: "성장", day: 61, range: "61~90일", img: "assets/img/growth/성장.svg" },
  { name: "성숙", day: 91, range: "91일~",   img: "assets/img/growth/성숙.svg" },
];

// 햇빛 단계 순서 (음지 < 반양지 < 양지)
const LIGHT_RANK = { "음지": 0, "반양지": 1, "양지": 2 };

// 식물마다 다른 아바타 배경색 (식물 번호로 정한다)
const AVATAR_COLORS = ["sky", "berry", "leaf", "clay", "sun"];

// ---------- 날짜 (내 컴퓨터 시간대 기준) ----------
// toISOString()은 UTC라서 한국 시간 새벽에는 하루 어긋나므로 직접 만든다
function localDateStr(d) {
  const mm = String(d.getMonth() + 1).padStart(2, "0");
  const dd = String(d.getDate()).padStart(2, "0");
  return `${d.getFullYear()}-${mm}-${dd}`;
}

// 오늘 기준으로 N일 전 날짜(yyyy-MM-dd)
function daysAgo(n) {
  const d = new Date();
  d.setDate(d.getDate() - n);
  return localDateStr(d);
}

function todayStr() { return daysAgo(0); }

// 두 날짜(yyyy-MM-dd) 사이의 일수 (to 기본값 = 오늘)
function daysBetween(fromStr, to = new Date()) {
  const a = new Date(fromStr + "T00:00:00");
  const b = new Date(localDateStr(to) + "T00:00:00");
  return Math.round((b - a) / 86400000);
}
