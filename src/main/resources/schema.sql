-- 沽清系统数据库表结构

-- 餐品表
CREATE TABLE IF NOT EXISTS dish (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    name VARCHAR(100) NOT NULL COMMENT '餐品名称',
    code VARCHAR(50) COMMENT '餐品编码',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-停用, 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='餐品表';

-- 餐品规格表
CREATE TABLE IF NOT EXISTS dish_specification (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    dish_id BIGINT NOT NULL COMMENT '餐品ID',
    spec_name VARCHAR(50) NOT NULL COMMENT '规格名称(如:大份/小份)',
    price DECIMAL(10,2) NOT NULL COMMENT '价格',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-停用, 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_dish_id (dish_id),
    FOREIGN KEY (dish_id) REFERENCES dish(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='餐品规格表';

-- 沽清类型枚举: TOTAL-按总数, PERIOD-按周期, TOTAL_PERIOD-按限制总数的周期型
-- 沽清设置表
CREATE TABLE IF NOT EXISTS sell_out_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    dish_id BIGINT NOT NULL COMMENT '餐品ID',
    spec_id BIGINT NOT NULL COMMENT '规格ID',
    sell_out_type VARCHAR(20) NOT NULL COMMENT '沽清类型: TOTAL-按总数, PERIOD-按周期, TOTAL_PERIOD-限制总数的周期型',
    
    -- 按总数模式的设置
    total_limit INT COMMENT '总数限制(按总数或组合模式时使用)',
    total_auto_cancel_type TINYINT COMMENT '自动取消类型: 1-永不取消, 2-营业日结束取消, 3-餐段结束取消',
    
    -- 按周期模式的设置
    period_type TINYINT COMMENT '周期类型: 1-营业日周期, 2-餐段周期(按周期或组合模式时使用)',
    
    -- 组合模式的额外总数限制
    combined_total_limit INT COMMENT '组合模式的总数限制',
    
    status TINYINT DEFAULT 1 COMMENT '状态: 0-已取消, 1-生效中',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    INDEX idx_dish_spec (dish_id, spec_id),
    INDEX idx_status (status),
    FOREIGN KEY (dish_id) REFERENCES dish(id),
    FOREIGN KEY (spec_id) REFERENCES dish_specification(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='沽清设置表';

-- 周期餐段设置表(用于餐段周期模式)
CREATE TABLE IF NOT EXISTS sell_out_period_segment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    config_id BIGINT NOT NULL COMMENT '沽清配置ID',
    segment_name VARCHAR(50) NOT NULL COMMENT '餐段名称(如:早餐/午餐/晚餐)',
    start_time TIME NOT NULL COMMENT '开始时间',
    end_time TIME NOT NULL COMMENT '结束时间',
    period_limit INT NOT NULL COMMENT '该餐段的限量数量',
    sort_order INT DEFAULT 0 COMMENT '排序(用于确定餐段顺序)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_config_id (config_id),
    FOREIGN KEY (config_id) REFERENCES sell_out_config(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='沽清周期餐段设置表';

-- 沽清库存记录表(记录当前周期/总数下的剩余库存)
CREATE TABLE IF NOT EXISTS sell_out_inventory (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    config_id BIGINT NOT NULL COMMENT '沽清配置ID',
    current_period_date DATE COMMENT '当前周期日期(营业日周期或总数模式时使用)',
    current_segment_id BIGINT COMMENT '当前餐段ID(餐段周期模式时使用)',
    remaining_total INT DEFAULT 0 COMMENT '剩余总数(按总数或组合模式)',
    remaining_period INT DEFAULT 0 COMMENT '剩余周期限量(按周期或组合模式)',
    sold_total INT DEFAULT 0 COMMENT '已售总数',
    sold_period INT DEFAULT 0 COMMENT '周期内已售数量',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    INDEX idx_config_id (config_id),
    INDEX idx_period (current_period_date),
    UNIQUE KEY uk_config_period_segment (config_id, current_period_date, current_segment_id),
    FOREIGN KEY (config_id) REFERENCES sell_out_config(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='沽清库存记录表';

-- 沽清库存扣减日志表
CREATE TABLE IF NOT EXISTS sell_out_inventory_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    config_id BIGINT NOT NULL COMMENT '沽清配置ID',
    inventory_id BIGINT NOT NULL COMMENT '库存记录ID',
    order_no VARCHAR(64) COMMENT '订单号',
    quantity INT NOT NULL COMMENT '扣减数量(正数为扣减,负数为回滚)',
    remaining_after INT NOT NULL COMMENT '扣减后剩余数量',
    operation_type TINYINT NOT NULL COMMENT '操作类型: 1-下单扣减, 2-取消回滚, 3-手动调整',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    
    INDEX idx_config_id (config_id),
    INDEX idx_order_no (order_no),
    INDEX idx_create_time (create_time),
    FOREIGN KEY (config_id) REFERENCES sell_out_config(id) ON DELETE CASCADE,
    FOREIGN KEY (inventory_id) REFERENCES sell_out_inventory(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='沽清库存扣减日志表';
