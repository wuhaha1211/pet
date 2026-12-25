-- 在已选中的练习库中运行，临时表随连接关闭而消失。
CREATE TEMPORARY TABLE day05_room (
    room_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    merchant_id BIGINT NOT NULL,
    room_name VARCHAR(16) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    capacity TINYINT UNSIGNED NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    UNIQUE (merchant_id, room_name)
) DEFAULT CHARSET=utf8mb4;

-- 练习表只演示类型和联合唯一约束，业务范围由应用层另行校验。
INSERT INTO day05_room (merchant_id, room_name, price, capacity)
VALUES (101, '独立房', 88.50, 1), (102, '独立房', 99.00, 1);

SELECT * FROM day05_room ORDER BY room_id;
DROP TEMPORARY TABLE day05_room;
