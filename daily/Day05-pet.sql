-- 仅在独立的空练习库运行。两张表故意不加 IF NOT EXISTS，避免复用旧数据。
CREATE DATABASE IF NOT EXISTS pet_learning DEFAULT CHARACTER SET utf8mb4;
USE pet_learning;
CREATE TABLE day05_owner (
    user_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    phone VARCHAR(20) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE day05_pet (
    pet_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    pet_name VARCHAR(16) NOT NULL,
    age INT,
    species VARCHAR(10) NOT NULL,
    owner_id BIGINT NOT NULL,
    FOREIGN KEY (owner_id) REFERENCES day05_owner(user_id)
) ENGINE=InnoDB;

-- 同一连接中执行。练习结束回滚，保留空表。再次练习从 START TRANSACTION 开始。
START TRANSACTION;
INSERT INTO day05_owner (user_id, username, phone) VALUES
    (1, '张三', '13800000001'), (2, '李四', '13800000002'), (3, '王五', '13800000003');
INSERT INTO day05_pet (pet_id, pet_name, age, species, owner_id) VALUES
    (1, '旺财', 3, 'DOG', 1), (2, '小白', 2, 'CAT', 1),
    (3, '旺财', 3, 'DOG', 2), (4, '咪咪', 5, 'CAT', 2), (5, '小黑', 1, 'DOG', 3);

-- 根据主人查询宠物
SELECT pet_id, pet_name FROM day05_pet WHERE owner_id = 1 ORDER BY pet_id;

-- 每页两条，取第二页
SELECT pet_id, pet_name, age FROM day05_pet
WHERE owner_id IN (1, 2)
ORDER BY age DESC, pet_id ASC
LIMIT 2, 2;

-- 只改张三的旺财，再比较两只旺财
UPDATE day05_pet SET age = 5 WHERE pet_id = 1 AND owner_id = 1;
SELECT ROW_COUNT() AS updated_rows;
SELECT pet_id, pet_name, age, owner_id FROM day05_pet WHERE pet_name = '旺财' ORDER BY pet_id;

-- 只删除王五的小黑
DELETE FROM day05_pet WHERE pet_id = 5 AND owner_id = 3;
SELECT ROW_COUNT() AS deleted_rows;
SELECT pet_id FROM day05_pet ORDER BY pet_id;
ROLLBACK;
SELECT COUNT(*) AS remaining_pets FROM day05_pet;
