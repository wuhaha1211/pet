-- 在空白练习会话中整段运行。只用临时表，断开连接自动清除。
SET NAMES utf8mb4;
SELECT DATEDIFF('2027-02-10','2027-02-03') AS nights,
       DATE_ADD('2027-01-10 23:50:00', INTERVAL 30 MINUTE) AS deadline,
       DATE_SUB('2027-01-10', INTERVAL 3 DAY) AS earlier,
       DATE_FORMAT('2027-01-10 15:30:00','%Y-%m') AS month_label;

-- 精简练习数据。固定统计月，便于在不同日期复现结果。
SET @month_start = '2027-01-01', @arrival = '2027-01-10', @departure = '2027-01-13';
CREATE TEMPORARY TABLE sys_user (user_id INT PRIMARY KEY, nickname VARCHAR(32));
INSERT INTO sys_user VALUES (1,'张三'),(2,'李四'),(3,'王五');
CREATE TEMPORARY TABLE pet (pet_id INT PRIMARY KEY, owner_id INT, pet_name VARCHAR(16), species VARCHAR(10));
INSERT INTO pet VALUES (11,1,'旺财','DOG'),(12,1,'小白','CAT'),(13,2,'旺财','DOG');
CREATE TEMPORARY TABLE merchant (merchant_id INT PRIMARY KEY, merchant_name VARCHAR(32), business_status VARCHAR(10), audit_status VARCHAR(10), deleted INT);
INSERT INTO merchant VALUES (101,'萌宠之家','OPEN','APPROVED',0),(102,'汪星人乐园','OPEN','APPROVED',0);
CREATE TEMPORARY TABLE room (room_id INT PRIMARY KEY, merchant_id INT, room_name VARCHAR(16), species VARCHAR(10), status VARCHAR(10), deleted INT);
INSERT INTO room VALUES (1,101,'独立房','DOG','ONLINE',0),(2,101,'共享房','DOG','ONLINE',0),
 (3,101,'猫咪房','CAT','ONLINE',0),(4,101,'维修房','DOG','ONLINE',0),(5,102,'独立房','DOG','ONLINE',0);
CREATE TEMPORARY TABLE room_unit (unit_id INT PRIMARY KEY, room_id INT, status VARCHAR(16));
INSERT INTO room_unit VALUES (10,1,'AVAILABLE'),(20,2,'AVAILABLE'),(21,2,'AVAILABLE'),
 (30,3,'AVAILABLE'),(40,4,'MAINTENANCE'),(50,5,'AVAILABLE');
CREATE TEMPORARY TABLE room_occupancy (unit_id INT, occupy_date DATE, PRIMARY KEY(unit_id,occupy_date));
INSERT INTO room_occupancy VALUES (10,'2027-01-13'),(20,'2027-01-10'),(21,'2027-01-11');
CREATE TEMPORARY TABLE boarding_order (order_id INT PRIMARY KEY, owner_id INT, pet_id INT,
 merchant_id INT, pet_name_snapshot VARCHAR(16), order_status VARCHAR(16), created_at DATE, check_out_time DATETIME);
INSERT INTO boarding_order VALUES
 (1,1,11,101,'旺财','COMPLETED','2026-12-28','2027-01-03 10:00:00'),
 (2,1,12,101,'小白','COMPLETED','2027-01-01','2027-01-03 11:00:00'),
 (3,2,13,101,'旺财','COMPLETED','2027-01-04','2027-01-07 14:00:00'),
 (4,1,11,101,'旺财','REFUNDED','2027-01-08',NULL),
 (5,2,13,102,'旺财','COMPLETED','2026-12-01','2026-12-04 10:00:00');
CREATE TEMPORARY TABLE payment_record (order_id INT, operation_type VARCHAR(10), amount DECIMAL(12,2), status VARCHAR(10));
INSERT INTO payment_record VALUES (1,'PAY',410,'SUCCESS'),(1,'PAY',100,'SUCCESS'),
 (1,'REFUND',50,'SUCCESS'),(2,'PAY',200,'SUCCESS'),(3,'PAY',300,'FAILED'),(3,'PAY',300,'SUCCESS'),
 (4,'PAY',150,'SUCCESS'),(4,'REFUND',150,'SUCCESS'),(5,'PAY',180,'SUCCESS');
CREATE TEMPORARY TABLE review (order_id INT PRIMARY KEY, rating INT, visible INT);
INSERT INTO review VALUES (1,5,1),(2,4,1),(3,1,0),(5,4,1);

-- 1. 张三的宠物。去掉 WHERE 可看到没有宠物的王五也保留一行。
SELECT u.nickname, p.pet_id, p.pet_name
FROM sys_user u LEFT JOIN pet p ON p.owner_id = u.user_id
WHERE u.user_id = 1 ORDER BY p.pet_id;

-- 2. 商家 101 的全部未删除房间
SELECT room_id, room_name FROM room WHERE merchant_id = 101 AND deleted = 0 ORDER BY room_id;

-- 3. 按订单查看主人和下单时的宠物名
SELECT o.order_id, u.nickname, o.pet_name_snapshot
FROM boarding_order o INNER JOIN sys_user u ON u.user_id = o.owner_id
WHERE o.owner_id = 1 ORDER BY o.order_id;

-- 4. 查本店狗房。先逐个排除任一晚被占用的隔间，再对房间去重。
SELECT DISTINCT r.room_id, r.room_name
FROM room r JOIN merchant m ON m.merchant_id = r.merchant_id
JOIN room_unit v ON v.room_id = r.room_id
WHERE m.merchant_id = 101 AND m.audit_status = 'APPROVED' AND m.business_status = 'OPEN' AND m.deleted = 0
  AND r.species = 'DOG' AND r.status = 'ONLINE' AND r.deleted = 0 AND v.status = 'AVAILABLE'
  AND @arrival < @departure AND NOT EXISTS (
    SELECT 1 FROM room_occupancy x WHERE x.unit_id = v.unit_id
      AND x.occupy_date >= @arrival AND x.occupy_date < @departure
  ) ORDER BY r.room_id;

-- 5. 本月完成的订单数，按实际离店时间统计
SELECT COUNT(*) AS completed_count FROM boarding_order
WHERE merchant_id = 101 AND order_status = 'COMPLETED'
  AND check_out_time >= @month_start AND check_out_time < DATE_ADD(@month_start, INTERVAL 1 MONTH);

-- 6. 本店每日净收入。先按订单汇总成功流水，再按完成日期合计。
SELECT DATE(o.check_out_time) AS completed_day, SUM(p.net) AS income
FROM boarding_order o JOIN (
    SELECT order_id, SUM(CASE WHEN operation_type='PAY' THEN amount ELSE -amount END) AS net
    FROM payment_record WHERE status='SUCCESS' GROUP BY order_id
) p ON p.order_id = o.order_id
WHERE o.merchant_id=101 AND o.order_status='COMPLETED'
GROUP BY DATE(o.check_out_time) ORDER BY completed_day;

-- 7. 公开评价均分最高的一家，实际均分相同取编号小者
SELECT o.merchant_id, ROUND(AVG(r.rating),1) AS score
FROM boarding_order o JOIN review r ON r.order_id=o.order_id
WHERE r.visible=1 AND o.order_status='COMPLETED'
GROUP BY o.merchant_id ORDER BY AVG(r.rating) DESC, o.merchant_id LIMIT 1;

-- 8. 全平台按种类统计已完成寄养次数和不同宠物数
SELECT p.species, COUNT(*) AS stays, COUNT(DISTINCT p.pet_id) AS pets
FROM boarding_order o JOIN pet p ON p.pet_id=o.pet_id
WHERE o.order_status='COMPLETED'
GROUP BY p.species ORDER BY p.species;

-- 加练：只保留有至少两次已完成寄养的种类
SELECT p.species FROM boarding_order o JOIN pet p ON p.pet_id=o.pet_id
WHERE o.order_status='COMPLETED' GROUP BY p.species HAVING COUNT(*) >= 2;
