-- 初始化测试数据

-- 插入餐品
INSERT INTO dish (name, code, status) VALUES 
('宫保鸡丁', 'GD001', 1),
('鱼香肉丝', 'YR002', 1),
('麻婆豆腐', 'MF003', 1),
('红烧肉', 'HS004', 1);

-- 插入餐品规格
INSERT INTO dish_specification (dish_id, spec_name, price, status) VALUES
(1, '小份', 28.00, 1),
(1, '大份', 48.00, 1),
(2, '小份', 26.00, 1),
(2, '大份', 42.00, 1),
(3, '标准份', 18.00, 1),
(4, '标准份', 58.00, 1);

-- 示例1: 按总数模式 - 宫保鸡丁小份，限量100份，永不取消
INSERT INTO sell_out_config (dish_id, spec_id, sell_out_type, total_limit, total_auto_cancel_type, period_type, combined_total_limit, status) VALUES
(1, 1, 'TOTAL', 100, 1, NULL, NULL, 1);

-- 示例2: 按周期模式（营业日周期）- 鱼香肉丝小份，每天限量50份
INSERT INTO sell_out_config (dish_id, spec_id, sell_out_type, total_limit, total_auto_cancel_type, period_type, combined_total_limit, status) VALUES
(2, 3, 'PERIOD', NULL, NULL, 1, NULL, 1);

INSERT INTO sell_out_period_segment (config_id, segment_name, start_time, end_time, period_limit, sort_order) VALUES
(2, '全天', '00:00:00', '23:59:59', 50, 0);

-- 示例3: 按周期模式（餐段周期）- 麻婆豆腐，早餐10份，午餐20份，晚餐15份
INSERT INTO sell_out_config (dish_id, spec_id, sell_out_type, total_limit, total_auto_cancel_type, period_type, combined_total_limit, status) VALUES
(3, 5, 'PERIOD', NULL, NULL, 2, NULL, 1);

INSERT INTO sell_out_period_segment (config_id, segment_name, start_time, end_time, period_limit, sort_order) VALUES
(3, '早餐', '06:00:00', '10:00:00', 10, 0),
(3, '午餐', '10:00:00', '14:00:00', 20, 1),
(3, '晚餐', '17:00:00', '21:00:00', 15, 2);

-- 示例4: 组合模式（限制总数的周期型）- 红烧肉标准份，营业日周期，每天限量30份，总共不超过200份
INSERT INTO sell_out_config (dish_id, spec_id, sell_out_type, total_limit, total_auto_cancel_type, period_type, combined_total_limit, status) VALUES
(4, 6, 'TOTAL_PERIOD', NULL, NULL, 1, 200, 1);

INSERT INTO sell_out_period_segment (config_id, segment_name, start_time, end_time, period_limit, sort_order) VALUES
(4, '全天', '00:00:00', '23:59:59', 30, 0);
