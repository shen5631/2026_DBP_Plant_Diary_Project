# 식물 관리 앱 (Plant Diary)

내 식물의 물주기, 질병, AI 진단을 기록하고 키운 일수에 따라 캐릭터가 자라는 모습을 보는 식물 일기 앱입니다.

- DB: MySQL 8.0 (8개 테이블, 3정규형) — `backend/.sql`
- 백엔드: Java 17, Spring Boot
- 프론트: HTML, CSS, JavaScript
- AI: Google Gemini API

## 실행 방법
1. MySQL에서 `backend/.sql` 실행 (DB와 필수·샘플 데이터 생성)
2. `backend/src/main/resources/application-dev.yml`을 만들고 MySQL 계정 입력

   ```yaml
   spring:
     datasource:
       username: root
       password: 비밀번호
       url: jdbc:mysql://localhost:3306/plant_diary?serverTimezone=Asia/Seoul&characterEncoding=UTF-8
       driver-class-name: com.mysql.cj.jdbc.Driver
   ```
3. (선택) AI 기능을 쓰려면 프로젝트 루트에 `.env` 파일을 만들고 `GEMINI_API_KEY=키` 입력
4. 백엔드 실행: `cd backend` 후 `gradlew.bat bootRun` (http://localhost:8080)
5. 프론트 실행: `cd frontend` 후 `python serve.py` (http://localhost:5500)
