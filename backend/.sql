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
                               sunlight    VARCHAR(20)  NOT NULL COMMENT '최소 햇빛량',
                               source      VARCHAR(20)  NOT NULL COMMENT '등록 방식',
                               PRIMARY KEY (species_id),
                               UNIQUE KEY uq_species_name (plant_name),
                               CONSTRAINT ck_species_water      CHECK (water > 0),
                               CONSTRAINT ck_species_water_size CHECK (water_size > 0),
                               CONSTRAINT ck_species_sunlight   CHECK (sunlight IN ('양지', '반양지', '음지')),
                               CONSTRAINT ck_species_source     CHECK (source IN ('HUMAN', 'AI'))
) ENGINE=InnoDB COMMENT='식물 종';

-- ---------------------------------------------------------
-- 2. 위치
-- ---------------------------------------------------------
CREATE TABLE location (
                          location_id    INT         NOT NULL AUTO_INCREMENT COMMENT '위치 아이디',
                          location_name  VARCHAR(50) NOT NULL COMMENT '위치 이름',
                          light_location VARCHAR(20) NOT NULL COMMENT '위치 햇빛',
                          PRIMARY KEY (location_id),
                          UNIQUE KEY uq_location_name (location_name),
                          CONSTRAINT ck_location_light CHECK (light_location IN ('양지', '반양지', '음지'))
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