-- =========================================================
-- 식물 관리 앱 (plant_diary)  /  MySQL 8.0.16 이상 (CHECK 제약 사용)
-- =========================================================
DROP DATABASE IF EXISTS plant_diary;
CREATE DATABASE plant_diary DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE plant_diary;

-- ---------------------------------------------------------
-- 1. 식물 종
-- ---------------------------------------------------------
CREATE TABLE plant_species (
    species_id  INT          NOT NULL AUTO_INCREMENT COMMENT '식물 종 아이디',
    plant_name  VARCHAR(50)  NOT NULL COMMENT '식물 종 이름',
    scientific  VARCHAR(100) NULL     COMMENT '식물 학명',
    water       INT          NOT NULL COMMENT '물 주기(일)',
    water_size  INT          NOT NULL COMMENT '물 양(ml)',
    sunlight    ENUM('양지', '반양지', '음지') NOT NULL COMMENT '최소 햇빛량',
    source      ENUM('HUMAN', 'AI') NOT NULL COMMENT '등록 방식',
    PRIMARY KEY (species_id),
    UNIQUE KEY uq_species_name (plant_name),
    CONSTRAINT ck_species_water      CHECK (water > 0),
    CONSTRAINT ck_species_water_size CHECK (water_size > 0)
) ENGINE=InnoDB COMMENT='식물 종';

-- ---------------------------------------------------------
-- 2. 위치
-- ---------------------------------------------------------
CREATE TABLE location (
    location_id    INT         NOT NULL AUTO_INCREMENT COMMENT '위치 아이디',
    location_name  VARCHAR(50) NOT NULL COMMENT '위치 이름',
    light_location ENUM('양지', '반양지', '음지') NOT NULL COMMENT '위치 햇빛',
    PRIMARY KEY (location_id),
    UNIQUE KEY uq_location_name (location_name)
) ENGINE=InnoDB COMMENT='위치';

-- ---------------------------------------------------------
-- 3. 내 식물
-- ---------------------------------------------------------
CREATE TABLE my_plant (
    plant_id    INT          NOT NULL AUTO_INCREMENT COMMENT '나의 식물 아이디',
    species_id  INT          NOT NULL COMMENT '식물 종 아이디',
    location_id INT          NOT NULL COMMENT '식물 위치 아이디',
    area        VARCHAR(100) NOT NULL COMMENT '지역',
    nickname    VARCHAR(50)  NOT NULL COMMENT '식물 닉네임',
    start_date  DATE         NOT NULL COMMENT '키우기 시작한 날짜',
    memo        TEXT         NULL     COMMENT '메모',
    PRIMARY KEY (plant_id),
    UNIQUE KEY uq_plant_nickname (nickname),
    CONSTRAINT fk_plant_species  FOREIGN KEY (species_id)  REFERENCES plant_species (species_id),
    CONSTRAINT fk_plant_location FOREIGN KEY (location_id) REFERENCES location (location_id)
) ENGINE=InnoDB COMMENT='나의 식물';

-- ---------------------------------------------------------
-- 4. 물주기 기록
-- ---------------------------------------------------------
CREATE TABLE water_log (
    log_id     INT  NOT NULL AUTO_INCREMENT COMMENT '물 주기 아이디',
    plant_id   INT  NOT NULL COMMENT '나의 식물 아이디',
    water_date DATE NOT NULL COMMENT '물준 날짜',
    water_ml   INT  NOT NULL COMMENT '물준 양(ml)',
    PRIMARY KEY (log_id),
    KEY idx_water_plant_date (plant_id, water_date),
    CONSTRAINT fk_water_plant FOREIGN KEY (plant_id) REFERENCES my_plant (plant_id) ON DELETE CASCADE,
    CONSTRAINT ck_water_ml CHECK (water_ml > 0)
) ENGINE=InnoDB COMMENT='물주기 기록';

-- ---------------------------------------------------------
-- 5. 성장 이미지 (모든 식물 공통, 참조용)
-- ---------------------------------------------------------
CREATE TABLE plant_img (
    img_id   INT          NOT NULL AUTO_INCREMENT COMMENT '이미지 아이디',
    img_name VARCHAR(50)  NOT NULL COMMENT '이미지 이름(성장 단계)',
    img_day  INT          NOT NULL COMMENT '이 이미지가 시작되는 일차',
    img_path VARCHAR(200) NOT NULL COMMENT '이미지 주소',
    PRIMARY KEY (img_id),
    UNIQUE KEY uq_img_day (img_day),
    CONSTRAINT ck_img_day CHECK (img_day > 0)
) ENGINE=InnoDB COMMENT='성장 단계별 캐릭터 이미지';

-- ---------------------------------------------------------
-- 6. 질병
-- ---------------------------------------------------------
CREATE TABLE disease (
    disease_id   INT         NOT NULL AUTO_INCREMENT COMMENT '질병 아이디',
    disease_name VARCHAR(50) NOT NULL COMMENT '질병 이름',
    disease_text TEXT        NULL     COMMENT '질병 증상 설명',
    PRIMARY KEY (disease_id),
    UNIQUE KEY uq_disease_name (disease_name)
) ENGINE=InnoDB COMMENT='질병';

-- ---------------------------------------------------------
-- 7. 질병 기록
-- ---------------------------------------------------------
CREATE TABLE disease_log (
    disease_log_id INT  NOT NULL AUTO_INCREMENT COMMENT '질병 기록 아이디',
    plant_id       INT  NOT NULL COMMENT '나의 식물 아이디',
    disease_id     INT  NOT NULL COMMENT '질병 아이디',
    disease_date   DATE NOT NULL COMMENT '질병 발생일',
    clear_date     DATE NULL     COMMENT '질병 해결일(NULL이면 진행 중)',
    PRIMARY KEY (disease_log_id),
    KEY idx_dlog_plant (plant_id),
    CONSTRAINT fk_dlog_plant   FOREIGN KEY (plant_id)   REFERENCES my_plant (plant_id) ON DELETE CASCADE,
    CONSTRAINT fk_dlog_disease FOREIGN KEY (disease_id) REFERENCES disease (disease_id),
    CONSTRAINT ck_dlog_clear   CHECK (clear_date IS NULL OR clear_date >= disease_date)
) ENGINE=InnoDB COMMENT='질병 기록';

-- ---------------------------------------------------------
-- 8. AI 진단 기록
-- ---------------------------------------------------------
CREATE TABLE ai_log (
    ai_log_id   INT  NOT NULL AUTO_INCREMENT COMMENT 'ai 진단 기록 아이디',
    plant_id    INT  NOT NULL COMMENT '나의 식물 아이디',
    ai_log_date DATE NOT NULL COMMENT 'ai 진단 실행일',
    user_text   TEXT NOT NULL COMMENT '유저 설명',
    ai_text     TEXT NULL     COMMENT 'ai 판단',
    PRIMARY KEY (ai_log_id),
    KEY idx_ailog_plant (plant_id),
    CONSTRAINT fk_ailog_plant FOREIGN KEY (plant_id) REFERENCES my_plant (plant_id) ON DELETE CASCADE
) ENGINE=InnoDB COMMENT='AI 진단 기록';


-- =========================================================
-- 필수 데이터
-- =========================================================

-- ---------------------------------------------------------
-- 9. location 데이터
-- ---------------------------------------------------------
INSERT INTO location (location_name, light_location) VALUES
    ('베란다',   '양지'),
    ('거실 창가', '양지'),
    ('거실 안쪽', '반양지'),
    ('방 창가',   '반양지'),
    ('책상 위',   '반양지'),
    ('침실',     '음지'),
    ('욕실',     '음지'),
    ('현관',     '음지');

-- ---------------------------------------------------------
-- 10. disease 데이터
-- ---------------------------------------------------------
INSERT INTO disease (disease_name, disease_text) VALUES
    ('응애',           '잎 뒷면에 작은 점과 거미줄 같은 것이 생기고, 잎이 하얗게 변하며 힘이 없어져요.'),
    ('깍지벌레',       '줄기와 잎에 하얀 솜이나 갈색 껍질 같은 벌레가 붙어 즙을 빨아먹고, 끈적한 액이 생겨요.'),
    ('뿌리썩음',       '줄기 아래쪽이 물렁하고 노랗게 변하며 흙에서 냄새가 나요. 물을 너무 자주 줄 때 생겨요.'),
    ('잎마름',         '잎 끝이 갈색으로 마르고 바삭해져요. 건조하거나 물이 부족할 때 생겨요.'),
    ('잎 노랗게 변함', '잎이 전체적으로 노랗게 변해요. 과습이나 빛 부족, 영양 부족이 원인일 수 있어요.'),
    ('잎 떨어짐',      '멀쩡하던 잎이 갑자기 떨어져요. 환경이 바뀌었거나 물 주기가 맞지 않을 때 생겨요.'),
    ('흰가루병',       '잎 위에 밀가루를 뿌린 것처럼 하얀 가루가 생겨요. 통풍이 안 되고 습할 때 생겨요.'),
    ('곰팡이병',       '잎이나 흙 위에 검거나 회색 곰팡이 얼룩이 생겨요. 습하고 공기가 고여 있을 때 생겨요.'),
    ('잎점병',         '잎에 갈색이나 검은 반점이 생기고 점점 커져요. 잎에 물이 오래 맺혀 있을 때 생겨요.'),
    ('웃자람',         '줄기가 가늘고 길게 늘어나고 잎 사이가 벌어져요. 햇빛이 부족할 때 생겨요.');

-- ---------------------------------------------------------
-- 11. img 데이터
-- ---------------------------------------------------------
INSERT INTO plant_img (img_name, img_day, img_path) VALUES
    ('새싹',  1, '/assets/img/growth/새싹.svg'),
    ('떡잎', 31, '/assets/img/growth/떡잎.svg'),
    ('성장', 61, '/assets/img/growth/성장.svg'),
    ('성숙', 91, '/assets/img/growth/성숙.svg');


-- =========================================================
-- 샘플 데이터
-- =========================================================

-- ---------------------------------------------------------
-- 12. plant_species 샘플
-- ---------------------------------------------------------
INSERT INTO plant_species (plant_name, scientific, water, water_size, sunlight, source) VALUES
    ('몬스테라',   'Monstera deliciosa', 7,  200, '반양지', 'HUMAN'),
    ('선인장',     'Cactaceae',          21, 50,  '양지',   'HUMAN'),
    ('스파티필름', 'Spathiphyllum',      5,  150, '음지',   'AI'),
    ('바질',       'Ocimum basilicum',   2,  100, '양지',   'AI');

-- ---------------------------------------------------------
-- 13. my_plant 샘플
-- ---------------------------------------------------------
INSERT INTO my_plant (species_id, location_id, area, nickname, start_date, memo) VALUES
    (1, 2, '서울', '몬이',   DATE_SUB(CURDATE(), INTERVAL 100 DAY), '새 잎이 계속 나와요'),
    (2, 1, '서울', '가시',   DATE_SUB(CURDATE(), INTERVAL 65 DAY),  NULL),
    (3, 6, '서울', '스피',   DATE_SUB(CURDATE(), INTERVAL 40 DAY),  '침실 공기정화용'),
    (4, 5, '서울', '바질이', DATE_SUB(CURDATE(), INTERVAL 10 DAY),  '요리에 쓸 거예요');

-- ---------------------------------------------------------
-- 14. water_log 샘플
-- ---------------------------------------------------------
INSERT INTO water_log (plant_id, water_date, water_ml) VALUES
    (1, DATE_SUB(CURDATE(), INTERVAL 22 DAY), 200),
    (1, DATE_SUB(CURDATE(), INTERVAL 15 DAY), 200),
    (1, DATE_SUB(CURDATE(), INTERVAL 8 DAY),  200),
    (2, DATE_SUB(CURDATE(), INTERVAL 30 DAY), 50),
    (2, DATE_SUB(CURDATE(), INTERVAL 9 DAY),  50),
    (3, DATE_SUB(CURDATE(), INTERVAL 6 DAY),  150),
    (3, DATE_SUB(CURDATE(), INTERVAL 3 DAY),  150),
    (4, DATE_SUB(CURDATE(), INTERVAL 4 DAY),  100),
    (4, DATE_SUB(CURDATE(), INTERVAL 2 DAY),  100);

-- ---------------------------------------------------------
-- 15. disease_log 샘플
-- ---------------------------------------------------------
INSERT INTO disease_log (plant_id, disease_id, disease_date, clear_date) VALUES
    (1, 4, DATE_SUB(CURDATE(), INTERVAL 20 DAY), DATE_SUB(CURDATE(), INTERVAL 12 DAY)),
    (3, 5, DATE_SUB(CURDATE(), INTERVAL 3 DAY),  NULL);

-- ---------------------------------------------------------
-- 16. ai_log 샘플
-- ---------------------------------------------------------
INSERT INTO ai_log (plant_id, ai_log_date, user_text, ai_text) VALUES
    (3, DATE_SUB(CURDATE(), INTERVAL 2 DAY), '잎이 노랗게 변하고 있어요',
     '가장 의심되는 원인: 과습일 수 있어요. 흙이 완전히 마를 때까지 물을 쉬고 통풍이 되는 곳에 두세요.');


-- =========================================================
-- JOIN 조회 
-- =========================================================

-- J1. 내 식물 + 질병 기록 + 질병 (my_plant, disease_log, disease)
SELECT p.plant_id,
       p.nickname,
       d.disease_name,
       l.disease_date,
       l.clear_date,
       CASE WHEN l.clear_date IS NULL THEN '진행 중' ELSE '해결' END AS status
FROM my_plant p
         JOIN disease_log l ON l.plant_id = p.plant_id
         JOIN disease d     ON d.disease_id = l.disease_id
ORDER BY (l.clear_date IS NOT NULL), l.disease_date DESC;

-- J2. 질병이 없는 식물도 함께 (my_plant LEFT JOIN disease_log)
SELECT p.nickname,
       COUNT(l.disease_log_id) AS disease_count
FROM my_plant p
         LEFT JOIN disease_log l ON l.plant_id = p.plant_id
GROUP BY p.plant_id, p.nickname;

-- J3. 내 식물 + 식물 종 + 위치 (my_plant, plant_species, location)
SELECT p.plant_id,
       p.nickname,
       s.plant_name,
       s.water,
       s.water_size,
       l.location_name,
       l.light_location,
       DATEDIFF(CURDATE(), p.start_date) + 1 AS days_grown
FROM my_plant p
         JOIN plant_species s ON s.species_id = p.species_id
         JOIN location l      ON l.location_id = p.location_id;

-- J4. 내 식물 + 물주기 기록 (my_plant, water_log)
SELECT p.nickname,
       w.water_date,
       w.water_ml
FROM my_plant p
         JOIN water_log w ON w.plant_id = p.plant_id
ORDER BY w.water_date DESC, w.log_id DESC;

-- J5. 내 식물 + AI 진단 기록 (my_plant, ai_log)
SELECT p.nickname,
       a.ai_log_date,
       a.user_text,
       a.ai_text
FROM my_plant p
         JOIN ai_log a ON a.plant_id = p.plant_id
ORDER BY a.ai_log_date DESC, a.ai_log_id DESC;

-- J6. 현재 성장 단계 (my_plant, plant_img: 키운 일수 이하 중 가장 큰 img_day)
SELECT p.nickname,
       DATEDIFF(CURDATE(), p.start_date) + 1 AS days_grown,
       i.img_name,
       i.img_path
FROM my_plant p
         LEFT JOIN plant_img i ON i.img_day = (SELECT MAX(img_day)
                                               FROM plant_img
                                               WHERE img_day <= DATEDIFF(CURDATE(), p.start_date) + 1);
