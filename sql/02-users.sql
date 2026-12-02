USE spring;
SET NAMES utf8mb4;

-- 애플리케이션이 testdb 테이블을 생성한 뒤 실행한다.
INSERT INTO testdb (name, age, gender)
SELECT sample.name, sample.age, sample.gender
FROM (
    SELECT '홍길동' AS name, 25 AS age, '남' AS gender
    UNION ALL SELECT '아저씨', 40, '남'
    UNION ALL SELECT '김영희', 30, '여'
    UNION ALL SELECT '이철수', 22, '남'
) AS sample
WHERE NOT EXISTS (
    SELECT 1 FROM testdb AS existing WHERE existing.name = sample.name
);

-- 이전 단계에서 이름만 입력한 강의 예시 행을 완성한다.
UPDATE testdb
SET age = COALESCE(age, 25), gender = COALESCE(gender, '남')
WHERE name = '홍길동' AND (age IS NULL OR gender IS NULL);

SELECT id, name, age, gender FROM testdb ORDER BY id;
