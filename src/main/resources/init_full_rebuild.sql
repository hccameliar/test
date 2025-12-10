-- 全量初始化脚本（openGauss）
-- 作用：重建所有表并写入示例数据，包含最新的货位结构（剩余容量/占用率/商品名列表）。
-- 注意：执行前请确认库中无同名表或已做好备份。

-- ==================== 删除旧表（按外键依赖顺序） ====================
DROP TABLE IF EXISTS inventory_log;
DROP TABLE IF EXISTS outbound_record;
DROP TABLE IF EXISTS inbound_record;
DROP TABLE IF EXISTS inventory;
DROP TABLE IF EXISTS storage_location;
DROP TABLE IF EXISTS goods;
DROP TABLE IF EXISTS warehouse;
DROP TABLE IF EXISTS "user";

-- ==================== 创建表 ====================

-- 1. 用户表
CREATE TABLE "user" (
    user_id SERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    real_name VARCHAR(100),
    role VARCHAR(20) DEFAULT 'user',
    status VARCHAR(20) DEFAULT 'active',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. 仓库表
CREATE TABLE warehouse (
    warehouse_id SERIAL PRIMARY KEY,
    warehouse_code VARCHAR(50) NOT NULL UNIQUE,
    warehouse_name VARCHAR(100) NOT NULL,
    location VARCHAR(200),
    manager_id INTEGER REFERENCES "user"(user_id),
    total_capacity INTEGER DEFAULT 0,
    used_capacity INTEGER DEFAULT 0,
    status VARCHAR(20) DEFAULT 'active',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 3. 货物表
CREATE TABLE goods (
    goods_id SERIAL PRIMARY KEY,
    goods_code VARCHAR(50) NOT NULL UNIQUE,
    goods_name VARCHAR(100) NOT NULL,
    category VARCHAR(50),
    specification VARCHAR(100),
    unit VARCHAR(20),
    volume NUMERIC(10, 2),
    weight NUMERIC(10, 2),
    min_stock INTEGER DEFAULT 0,
    max_stock INTEGER DEFAULT 0,
    status VARCHAR(20) DEFAULT 'active',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 4. 存储位置表（新结构）
CREATE TABLE storage_location (
    location_id SERIAL PRIMARY KEY,
    warehouse_id INTEGER NOT NULL REFERENCES warehouse(warehouse_id),
    location_code VARCHAR(50) NOT NULL,
    capacity NUMERIC(10, 2) NOT NULL,
    remaining_capacity NUMERIC(10, 2) DEFAULT 0, -- 剩余容量
    current_goods_names TEXT,                    -- JSON 数组字符串
    status NUMERIC(5, 2) DEFAULT 0,              -- 占用率百分比
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(warehouse_id, location_code)
);

-- 5. 库存表
CREATE TABLE inventory (
    inventory_id SERIAL PRIMARY KEY,
    goods_id INTEGER NOT NULL REFERENCES goods(goods_id),
    warehouse_id INTEGER NOT NULL REFERENCES warehouse(warehouse_id),
    location_id INTEGER REFERENCES storage_location(location_id),
    quantity INTEGER DEFAULT 0,
    last_update TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 6. 入库记录表
CREATE TABLE inbound_record (
    record_id SERIAL PRIMARY KEY,
    goods_id INTEGER NOT NULL REFERENCES goods(goods_id),
    warehouse_id INTEGER NOT NULL REFERENCES warehouse(warehouse_id),
    location_code VARCHAR(50),
    quantity INTEGER NOT NULL,
    operator_id INTEGER REFERENCES "user"(user_id),
    status VARCHAR(20) DEFAULT 'completed',
    inbound_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 7. 出库记录表
CREATE TABLE outbound_record (
    record_id SERIAL PRIMARY KEY,
    goods_id INTEGER NOT NULL REFERENCES goods(goods_id),
    warehouse_id INTEGER NOT NULL REFERENCES warehouse(warehouse_id),
    location_code VARCHAR(50),
    quantity INTEGER NOT NULL,
    operator_id INTEGER REFERENCES "user"(user_id),
    status VARCHAR(20) DEFAULT 'completed',
    outbound_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 8. 库存日志表
CREATE TABLE inventory_log (
    log_id SERIAL PRIMARY KEY,
    operation_type VARCHAR(20) NOT NULL,
    goods_id INTEGER NOT NULL REFERENCES goods(goods_id),
    warehouse_id INTEGER NOT NULL REFERENCES warehouse(warehouse_id),
    location_code VARCHAR(50),
    quantity_change INTEGER,
    before_quantity INTEGER,
    after_quantity INTEGER,
    operator_id INTEGER REFERENCES "user"(user_id),
    operation_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    remark VARCHAR(500)
);

-- ==================== 插入初始数据 ====================

-- 用户
INSERT INTO "user" (username, password, real_name, role, status) VALUES
('admin', 'admin123', '管理员', 'admin', 'active'),
('manager1', 'manager123', '仓库经理1', 'manager', 'active'),
('manager2', 'manager123', '仓库经理2', 'manager', 'active'),
('operator1', 'operator123', '操作员1', 'operator', 'active'),
('operator2', 'operator123', '操作员2', 'operator', 'active');

-- 仓库（total/used 按货位计算结果填充）
INSERT INTO warehouse (warehouse_code, warehouse_name, location, manager_id, total_capacity, used_capacity, status) VALUES
('WH001', '北京仓库', '北京市朝阳区', 2, 500, 8, 'active'),
('WH002', '上海仓库', '上海市浦东新区', 3, 500, 11, 'active'),
('WH003', '深圳仓库', '深圳市南山区', 2, 260, 18, 'active');

-- 货物
INSERT INTO goods (goods_code, goods_name, category, specification, unit, volume, weight, min_stock, max_stock, status) VALUES
('G001', '笔记本电脑', '电子产品', '15.6英寸', '台', 0.05, 2.5, 10, 100, 'active'),
('G002', '无线鼠标', '电子产品', '2.4GHz', '个', 0.01, 0.1, 50, 500, 'active'),
('G003', '机械键盘', '电子产品', '青轴', '个', 0.02, 0.8, 30, 300, 'active'),
('G004', '显示器', '电子产品', '27英寸', '台', 0.08, 5.0, 5, 50, 'active'),
('G005', '办公椅', '家具', '人体工学', '把', 0.30, 15.0, 10, 100, 'active'),
('G006', '办公桌', '家具', '1.2m', '张', 0.50, 30.0, 5, 50, 'active'),
('G007', 'A4纸', '办公用品', '500张/包', '包', 0.01, 2.5, 100, 1000, 'active'),
('G008', '中性笔', '办公用品', '0.5mm', '盒', 0.005, 0.2, 200, 2000, 'active');

-- 存储位置（容量、剩余容量、占用率、商品名列表已按库存折算）
-- 货位使用情况按 inventory 数据折算：remaining_capacity = capacity - Σ(体积*数量)，status 为占用百分比。
INSERT INTO storage_location (location_id, warehouse_id, location_code, capacity, remaining_capacity, current_goods_names, status, create_time) VALUES
-- 仓库1
(1, 1, 'A-01-01', 100.0, 97.50, '["笔记本电脑"]', 2.50, CURRENT_TIMESTAMP),
(2, 1, 'A-01-02', 100.0, 98.00, '["无线鼠标"]', 2.00, CURRENT_TIMESTAMP),
(3, 1, 'A-02-01', 100.0, 97.00, '["机械键盘"]', 3.00, CURRENT_TIMESTAMP),
(4, 1, 'B-01-01', 200.0, 200.00, '[]', 0.00, CURRENT_TIMESTAMP),
-- 仓库2
(5, 2, 'A-01-01', 150.0, 148.40, '["显示器"]', 1.07, CURRENT_TIMESTAMP),
(6, 2, 'A-01-02', 150.0, 141.00, '["办公椅"]', 6.00, CURRENT_TIMESTAMP),
(7, 2, 'B-01-01', 200.0, 200.00, '[]', 0.00, CURRENT_TIMESTAMP),
-- 仓库3
(8, 3, 'A-01-01', 80.0, 72.50, '["办公桌"]', 9.38, CURRENT_TIMESTAMP),
(9, 3, 'A-01-02', 80.0, 75.00, '["A4纸"]', 6.25, CURRENT_TIMESTAMP),
(10, 3, 'B-01-01', 100.0, 95.00, '["中性笔"]', 5.00, CURRENT_TIMESTAMP);

-- 库存
INSERT INTO inventory (inventory_id, goods_id, warehouse_id, location_id, quantity, last_update) VALUES
(1, 1, 1, 1, 50, CURRENT_TIMESTAMP),
(2, 2, 1, 2, 200, CURRENT_TIMESTAMP),
(3, 3, 1, 3, 150, CURRENT_TIMESTAMP),
(4, 4, 2, 5, 20, CURRENT_TIMESTAMP),
(5, 5, 2, 6, 30, CURRENT_TIMESTAMP),
(6, 6, 3, 8, 15, CURRENT_TIMESTAMP),
(7, 7, 3, 9, 500, CURRENT_TIMESTAMP),
(8, 8, 3, 10, 1000, CURRENT_TIMESTAMP);

-- 入库记录
INSERT INTO inbound_record (record_id, goods_id, warehouse_id, location_code, quantity, operator_id, status, inbound_time) VALUES
(1, 1, 1, 'A-01-01', 50, 4, 'completed', CURRENT_TIMESTAMP),
(2, 2, 1, 'A-01-02', 200, 4, 'completed', CURRENT_TIMESTAMP),
(3, 3, 1, 'A-02-01', 150, 5, 'completed', CURRENT_TIMESTAMP),
(4, 4, 2, 'A-01-01', 20, 4, 'completed', CURRENT_TIMESTAMP),
(5, 5, 2, 'A-01-02', 30, 5, 'completed', CURRENT_TIMESTAMP),
(6, 6, 3, 'A-01-01', 15, 4, 'completed', CURRENT_TIMESTAMP),
(7, 7, 3, 'A-01-02', 500, 5, 'completed', CURRENT_TIMESTAMP),
(8, 8, 3, 'B-01-01', 1000, 4, 'completed', CURRENT_TIMESTAMP);

-- 出库记录
INSERT INTO outbound_record (record_id, goods_id, warehouse_id, location_code, quantity, operator_id, status, outbound_time) VALUES
(1, 1, 1, 'A-01-01', 10, 4, 'completed', CURRENT_TIMESTAMP),
(2, 2, 1, 'A-01-02', 50, 5, 'completed', CURRENT_TIMESTAMP),
(3, 4, 2, 'A-01-01', 5, 4, 'completed', CURRENT_TIMESTAMP);

-- 库存日志
INSERT INTO inventory_log (log_id, operation_type, goods_id, warehouse_id, location_code, quantity_change, before_quantity, after_quantity, operator_id, operation_time, remark) VALUES
(1, 'inbound', 1, 1, 'A-01-01', 50, 0, 50, 4, CURRENT_TIMESTAMP, '初始入库'),
(2, 'inbound', 2, 1, 'A-01-02', 200, 0, 200, 4, CURRENT_TIMESTAMP, '初始入库'),
(3, 'outbound', 1, 1, 'A-01-01', -10, 50, 40, 4, CURRENT_TIMESTAMP, '销售出库'),
(4, 'inbound', 3, 1, 'A-02-01', 150, 0, 150, 5, CURRENT_TIMESTAMP, '采购入库'),
(5, 'inbound', 4, 2, 'A-01-01', 20, 0, 20, 4, CURRENT_TIMESTAMP, '初始入库'),
(6, 'outbound', 4, 2, 'A-01-01', -5, 20, 15, 5, CURRENT_TIMESTAMP, '销售出库'),
(7, 'inbound', 5, 2, 'A-01-02', 30, 0, 30, 5, CURRENT_TIMESTAMP, '初始入库'),
(8, 'inbound', 6, 3, 'A-01-01', 15, 0, 15, 4, CURRENT_TIMESTAMP, '初始入库'),
(9, 'inbound', 7, 3, 'A-01-02', 500, 0, 500, 5, CURRENT_TIMESTAMP, '初始入库'),
(10, 'inbound', 8, 3, 'B-01-01', 1000, 0, 1000, 4, CURRENT_TIMESTAMP, '初始入库');

-- ==================== 索引 ====================
CREATE INDEX idx_user_username ON "user"(username);
CREATE INDEX idx_warehouse_code ON warehouse(warehouse_code);
CREATE INDEX idx_warehouse_manager_id ON warehouse(manager_id);
CREATE INDEX idx_goods_code ON goods(goods_code);
CREATE INDEX idx_goods_category ON goods(category);
CREATE INDEX idx_storage_location_warehouse_id ON storage_location(warehouse_id);
CREATE INDEX idx_storage_location_code ON storage_location(location_code);
CREATE INDEX idx_inventory_goods_id ON inventory(goods_id);
CREATE INDEX idx_inventory_warehouse_id ON inventory(warehouse_id);
CREATE INDEX idx_inventory_location_id ON inventory(location_id);
CREATE INDEX idx_inbound_goods_id ON inbound_record(goods_id);
CREATE INDEX idx_inbound_warehouse_id ON inbound_record(warehouse_id);
CREATE INDEX idx_inbound_operator_id ON inbound_record(operator_id);
CREATE INDEX idx_inbound_time ON inbound_record(inbound_time);
CREATE INDEX idx_outbound_goods_id ON outbound_record(goods_id);
CREATE INDEX idx_outbound_warehouse_id ON outbound_record(warehouse_id);
CREATE INDEX idx_outbound_operator_id ON outbound_record(operator_id);
CREATE INDEX idx_outbound_time ON outbound_record(outbound_time);
CREATE INDEX idx_inventory_log_goods_id ON inventory_log(goods_id);
CREATE INDEX idx_inventory_log_warehouse_id ON inventory_log(warehouse_id);
CREATE INDEX idx_inventory_log_operator_id ON inventory_log(operator_id);
CREATE INDEX idx_inventory_log_operation_time ON inventory_log(operation_time);

