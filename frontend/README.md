# 식물 관리 앱 - 프론트 (HTML / CSS / JS)

Figma 디자인을 HTML/CSS/JS로 구현하고, 백엔드(Spring Boot) API에 연결한 버전입니다. 데이터는 모두 서버에서 받습니다.

## 실행
1. MySQL을 켜고 `backend`를 실행합니다 (기본 `http://localhost:8080`).
2. `frontend` 폴더에서 `serve.py`를 실행합니다. 빌드는 필요 없습니다.

```powershell
cd frontend
python serve.py          # 5500번 포트
python serve.py 8000     # 다른 포트로 열고 싶을 때
```
3. 브라우저에서 `http://localhost:5500` (또는 연 포트)을 엽니다.

`python -m http.server`는 Windows 설정에 따라 css, js, svg 파일의 형식을 잘못 알려줘서 화면이 스타일 없이 보이거나 아이콘이 깨질 수 있습니다. `serve.py`는 형식을 직접 지정해서 이 문제를 막습니다.

백엔드 CORS가 허용하는 주소는 `http://localhost:5500`, `5173`, `3000`, `8000` 입니다. 다른 포트로 열면 `backend/.../config/cors_config.java`에 추가하고 백엔드를 재시작해야 합니다.

### 백엔드 주소 바꾸기
기본은 `http://localhost:8080/api` 입니다. 다른 주소를 쓰려면 한 번만 이렇게 열면 브라우저가 기억합니다.
```
http://localhost:5500/index.html?api=http://localhost:8081/api
```

## 화면
| 파일 | 화면 | 쓰는 API |
|---|---|---|
| `index.html` | 내 정원 | `GET /plants`, `GET /plants/{id}`, `GET /plants/{id}/diseases`, `POST /plants/{id}/waters` |
| `plant-detail.html?id=` | 식물 상세 | `GET /plants/{id}`, `/growth`, `/waters?limit=3`, `DELETE /plants/{id}` |
| `plant-add.html` | 식물 등록 (AI로 찾기 / 직접 입력) | `GET /species?keyword=`, `POST /species/ai-lookup`, `POST /species`, `GET /locations`, `POST /plants` |
| `care.html` | 관리 기록 (`#water` `#history`) | `GET·POST /plants/{id}/waters` |
| `disease.html` | 질병 관리 (`#record` `#history` `#ai`) | `GET /diseases`, `GET·POST /plants/{id}/diseases`, `PATCH /disease-logs/{id}/clear`, `GET·POST /plants/{id}/ai-diagnosis` |

## 폴더
```
css/style.css, pages.css   스타일 (색상 토큰, 탭바, 카드, 버튼 ...)
js/config.js     성장 단계 이미지, 아바타 색, 날짜 계산 도우미
js/api.js        fetch 호출 모음 (서버 오류 메시지를 화면에 그대로 보여줌)
js/common.js     하단 탭바, 토스트, 확인 창, 식물 데이터 불러오기, 화면 조각
js/*.js          화면별 스크립트
assets/img/growth/   성장 단계 이미지 4장 (plant_img 에 해당)
assets/icons/        아이콘
```

## 성장 이미지
- 서버(`plant_img.img_path`)가 경로를 주면 그 이미지를 쓰고, `plant_img`가 비어 있으면 `js/config.js`의 `STAGES` 기본 이미지로 대신 보여줍니다.
- DB에 넣을 때는 `img_path`를 `/assets/img/growth/새싹.svg` 처럼 이 폴더의 실제 파일 경로와 같게 쓰세요.
- `STAGES`의 단계 이름과 시작 일차(1, 31, 61, 91)는 DB `plant_img`와 같아야 합니다.
