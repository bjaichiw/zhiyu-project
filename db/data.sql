-- =============================================================
-- 初始化数据（在 schema.sql 之后执行）
-- 说明：管理员与演示用户密码均为 123456（BCrypt）
--       哈希：$2a$10$kZulhbk.WC/uqjSm8gl4oOxu6q3f.cg5Hv4PL6SpEHPZ6Cckn.T9u
-- =============================================================
USE zhiyu_match;

-- -------------------------------------------------------------
-- 管理员
-- -------------------------------------------------------------
INSERT INTO t_admin (username, password, nickname, role, status) VALUES
('admin', '$2a$10$kZulhbk.WC/uqjSm8gl4oOxu6q3f.cg5Hv4PL6SpEHPZ6Cckn.T9u', '超级管理员', 'SUPER', 1),
('oper',  '$2a$10$kZulhbk.WC/uqjSm8gl4oOxu6q3f.cg5Hv4PL6SpEHPZ6Cckn.T9u', '运营小明',   'OPER',  1);

-- -------------------------------------------------------------
-- 会员套餐
-- -------------------------------------------------------------
INSERT INTO t_member_plan (name, price, original_price, days, rights, sort, status) VALUES
('月卡', 3000, 4800, 30,
 '查看谁看过我;解锁喜欢我的人;每日聊天申请上限 50 次;会员标识', 1, 1),
('季卡', 8800, 14400, 90,
 '查看谁看过我;解锁喜欢我的人;每日聊天申请上限 50 次;会员标识', 2, 1),
('年卡', 29800, 57600, 365,
 '查看谁看过我;解锁喜欢我的人;每日聊天申请上限 50 次;会员标识', 3, 1);

-- -------------------------------------------------------------
-- 演示用户（密码同为 123456）
-- -------------------------------------------------------------
INSERT INTO t_user (id, phone, password, status, verify_status, role, member_level, member_expire_at, token_version) VALUES
(1, '13800000001', '$2a$10$kZulhbk.WC/uqjSm8gl4oOxu6q3f.cg5Hv4PL6SpEHPZ6Cckn.T9u', 0, 2, 'USER', 1, DATE_ADD(NOW(), INTERVAL 30 DAY), 0),
(2, '13800000002', '$2a$10$kZulhbk.WC/uqjSm8gl4oOxu6q3f.cg5Hv4PL6SpEHPZ6Cckn.T9u', 0, 2, 'USER', 0, NULL, 0),
(3, '13800000003', '$2a$10$kZulhbk.WC/uqjSm8gl4oOxu6q3f.cg5Hv4PL6SpEHPZ6Cckn.T9u', 0, 2, 'USER', 0, NULL, 0),
(4, '13800000004', '$2a$10$kZulhbk.WC/uqjSm8gl4oOxu6q3f.cg5Hv4PL6SpEHPZ6Cckn.T9u', 0, 1, 'USER', 0, NULL, 0);

INSERT INTO t_user_profile (user_id, nickname, gender, birthday, height, education, occupation, income, city, marital_status, intro, completeness) VALUES
(1, '林小满', 2, '1997-05-12', 165, '本科', '产品经理', '20-50w', '杭州', 1, '喜欢爬山和摄影，希望遇到聊得来的人。', 90),
(2, '陈亦然', 1, '1995-08-03', 178, '硕士', '软件工程师', '20-50w', '杭州', 1, '常年写代码，周末会去骑行。', 85),
(3, '周韵',   2, '1999-02-20', 162, '本科', '设计师',   '10-20w', '上海', 1, '爱看展、爱做饭。', 80),
(4, '许青山', 1, '1996-11-09', 180, '本科', '教师',     '10-20w', '杭州', 1, '带学生做科创，生活规律。', 75);

INSERT INTO t_user_privacy (user_id, allow_search, show_phone, show_visit, hide_online) VALUES
(1, 1, 0, 1, 0),
(2, 1, 0, 1, 0),
(3, 0, 0, 0, 1),
(4, 1, 0, 1, 0);

INSERT INTO t_mate_condition (user_id, age_min, age_max, height_min, height_max, education, city, marital_status) VALUES
(1, 26, 38, 170, 190, NULL, '杭州', 1),
(2, 24, 34, 155, 175, NULL, NULL,   1),
(3, 26, 40, 175, 190, NULL, '上海', 1),
(4, 24, 33, 155, 172, NULL, '杭州', 1);

-- -------------------------------------------------------------
-- 活动
-- -------------------------------------------------------------
INSERT INTO t_activity (title, cover, description, city, location, address_detail, start_time, end_time, max_count, joined_count, fee) VALUES
('周末读书交友会', NULL, '一起读一本书，聊聊各自的故事。含茶歇，请提前 10 分钟到场。',
 '杭州', '西湖区', '西湖区文三路 100 号 3 楼多功能厅',
 DATE_ADD(NOW(), INTERVAL 7 DAY), DATE_ADD(NOW(), INTERVAL 7 DAY) + INTERVAL 3 HOUR, 20, 0, 0),
('环湖骑行局', NULL, '沿湘湖骑行一圈约 15 公里，提供水和补给，请自备头盔。',
 '杭州', '萧山区', '萧山区湘湖景区北门集合',
 DATE_ADD(NOW(), INTERVAL 14 DAY), DATE_ADD(NOW(), INTERVAL 14 DAY) + INTERVAL 4 HOUR, 12, 0, 0);
