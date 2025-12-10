-- openGauss 智能仓储管理系统初始化脚本
-- 建表语句和初始数据

-- ==================== 创建表 ====================

-- 1. 用户表
CREATE TABLE IF NOT EXISTS "user" (
    user_id SERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    real_name VARCHAR(100),
    role VARCHAR(20) DEFAULT 'user',
    status VARCHAR(20) DEFAULT 'active',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. 仓库表
CREATE TABLE IF NOT EXISTS warehouse (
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
CREATE TABLE IF NOT EXISTS goods (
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

-- 4. 存储位置表
CREATE TABLE IF NOT EXISTS storage_location (
    location_id SERIAL PRIMARY KEY,
    warehouse_id INTEGER NOT NULL REFERENCES warehouse(warehouse_id),
    location_code VARCHAR(50) NOT NULL,
    capacity NUMERIC(10, 2),
    current_goods_id INTEGER REFERENCES goods(goods_id),
    status VARCHAR(20) DEFAULT 'available',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(warehouse_id, location_code)
);

-- 5. 库存表
CREATE TABLE IF NOT EXISTS inventory (
    inventory_id SERIAL PRIMARY KEY,
    goods_id INTEGER NOT NULL REFERENCES goods(goods_id),
    warehouse_id INTEGER NOT NULL REFERENCES warehouse(warehouse_id),
    location_id INTEGER REFERENCES storage_location(location_id),
    quantity INTEGER DEFAULT 0,
    last_update TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 6. 入库记录表
CREATE TABLE IF NOT EXISTS inbound_record (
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
CREATE TABLE IF NOT EXISTS outbound_record (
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
CREATE TABLE IF NOT EXISTS inventory_log (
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

-- 1. 插入用户数据
INSERT INTO "user" (username, password, real_name, role, status) VALUES
('admin', 'admin123', '管理员', 'admin', 'active'),
('manager1', 'manager123', '仓库经理1', 'manager', 'active'),
('manager2', 'manager123', '仓库经理2', 'manager', 'active'),
('operator1', 'operator123', '操作员1', 'operator', 'active'),
('operator2', 'operator123', '操作员2', 'operator', 'active');

-- 2. 插入仓库数据
INSERT INTO warehouse (warehouse_code, warehouse_name, location, manager_id, total_capacity, used_capacity, status) VALUES
('WH001', '北京仓库', '北京市朝阳区', 2, 10000, 3500, 'active'),
('WH002', '上海仓库', '上海市浦东新区', 3, 15000, 5200, 'active'),
('WH003', '深圳仓库', '深圳市南山区', 2, 8000, 2100, 'active');

-- 3. 插入货物数据
INSERT INTO goods (goods_code, goods_name, category, specification, unit, volume, weight, min_stock, max_stock, status) VALUES
('G001', '笔记本电脑', '电子产品', '15.6英寸', '台', 0.05, 2.5, 10, 100, 'active'),
('G002', '无线鼠标', '电子产品', '2.4GHz', '个', 0.01, 0.1, 50, 500, 'active'),
('G003', '机械键盘', '电子产品', '青轴', '个', 0.02, 0.8, 30, 300, 'active'),
('G004', '显示器', '电子产品', '27英寸', '台', 0.08, 5.0, 5, 50, 'active'),
('G005', '办公椅', '家具', '人体工学', '把', 0.3, 15.0, 10, 100, 'active'),
('G006', '办公桌', '家具', '1.2m', '张', 0.5, 30.0, 5, 50, 'active'),
('G007', 'A4纸', '办公用品', '500张/包', '包', 0.01, 2.5, 100, 1000, 'active'),
('G008', '中性笔', '办公用品', '0.5mm', '盒', 0.005, 0.2, 200, 2000, 'active');

-- 4. 插入存储位置数据
INSERT INTO storage_location (warehouse_id, location_code, capacity, current_goods_id, status) VALUES
(1, 'A-01-01', 100.0, 1, 'occupied'),
(1, 'A-01-02', 100.0, 2, 'occupied'),
(1, 'A-02-01', 100.0, 3, 'available'),
(1, 'B-01-01', 200.0, NULL, 'available'),
(2, 'A-01-01', 150.0, 4, 'occupied'),
(2, 'A-01-02', 150.0, 5, 'occupied'),
(2, 'B-01-01', 200.0, NULL, 'available'),
(3, 'A-01-01', 80.0, 6, 'occupied'),
(3, 'A-01-02', 80.0, 7, 'occupied'),
(3, 'B-01-01', 100.0, 8, 'occupied');

-- 5. 插入库存数据
INSERT INTO inventory (goods_id, warehouse_id, location_id, quantity) VALUES
(1, 1, 1, 50),
(2, 1, 2, 200),
(3, 1, 3, 150),
(4, 2, 5, 20),
(5, 2, 6, 30),
(6, 3, 8, 15),
(7, 3, 9, 500),
(8, 3, 10, 1000);

-- 6. 插入入库记录数据
INSERT INTO inbound_record (goods_id, warehouse_id, location_code, quantity, operator_id, status) VALUES
(1, 1, 'A-01-01', 50, 4, 'completed'),
(2, 1, 'A-01-02', 200, 4, 'completed'),
(3, 1, 'A-02-01', 150, 5, 'completed'),
(4, 2, 'A-01-01', 20, 4, 'completed'),
(5, 2, 'A-01-02', 30, 5, 'completed'),
(6, 3, 'A-01-01', 15, 4, 'completed'),
(7, 3, 'A-01-02', 500, 5, 'completed'),
(8, 3, 'B-01-01', 1000, 4, 'completed');

-- 7. 插入出库记录数据
INSERT INTO outbound_record (goods_id, warehouse_id, location_code, quantity, operator_id, status) VALUES
(1, 1, 'A-01-01', 10, 4, 'completed'),
(2, 1, 'A-01-02', 50, 5, 'completed'),
(4, 2, 'A-01-01', 5, 4, 'completed');

-- 8. 插入库存日志数据
INSERT INTO inventory_log (operation_type, goods_id, warehouse_id, location_code, quantity_change, before_quantity, after_quantity, operator_id, remark) VALUES
('inbound', 1, 1, 'A-01-01', 50, 0, 50, 4, '初始入库'),
('inbound', 2, 1, 'A-01-02', 200, 0, 200, 4, '初始入库'),
('outbound', 1, 1, 'A-01-01', -10, 50, 40, 4, '销售出库'),
('inbound', 3, 1, 'A-02-01', 150, 0, 150, 5, '采购入库'),
('inbound', 4, 2, 'A-01-01', 20, 0, 20, 4, '初始入库'),
('outbound', 4, 2, 'A-01-01', -5, 20, 15, 5, '销售出库'),
('inbound', 5, 2, 'A-01-02', 30, 0, 30, 5, '初始入库'),
('inbound', 6, 3, 'A-01-01', 15, 0, 15, 4, '初始入库'),
('inbound', 7, 3, 'A-01-02', 500, 0, 500, 5, '初始入库'),
('inbound', 8, 3, 'B-01-01', 1000, 0, 1000, 4, '初始入库');

-- ==================== 创建索引 ====================

-- 用户表索引
CREATE INDEX idx_user_username ON "user"(username);

-- 仓库表索引
CREATE INDEX idx_warehouse_code ON warehouse(warehouse_code);
CREATE INDEX idx_warehouse_manager_id ON warehouse(manager_id);

-- 货物表索引
CREATE INDEX idx_goods_code ON goods(goods_code);
CREATE INDEX idx_goods_category ON goods(category);

-- 存储位置表索引
CREATE INDEX idx_storage_location_warehouse_id ON storage_location(warehouse_id);
CREATE INDEX idx_storage_location_code ON storage_location(location_code);

-- 库存表索引
CREATE INDEX idx_inventory_goods_id ON inventory(goods_id);
CREATE INDEX idx_inventory_warehouse_id ON inventory(warehouse_id);
CREATE INDEX idx_inventory_location_id ON inventory(location_id);

-- 入库记录表索引
CREATE INDEX idx_inbound_goods_id ON inbound_record(goods_id);
CREATE INDEX idx_inbound_warehouse_id ON inbound_record(warehouse_id);
CREATE INDEX idx_inbound_operator_id ON inbound_record(operator_id);
CREATE INDEX idx_inbound_time ON inbound_record(inbound_time);

-- 出库记录表索引
CREATE INDEX idx_outbound_goods_id ON outbound_record(goods_id);
CREATE INDEX idx_outbound_warehouse_id ON outbound_record(warehouse_id);
CREATE INDEX idx_outbound_operator_id ON outbound_record(operator_id);
CREATE INDEX idx_outbound_time ON outbound_record(outbound_time);

-- 库存日志表索引
CREATE INDEX idx_inventory_log_goods_id ON inventory_log(goods_id);
CREATE INDEX idx_inventory_log_warehouse_id ON inventory_log(warehouse_id);
CREATE INDEX idx_inventory_log_operator_id ON inventory_log(operator_id);
CREATE INDEX idx_inventory_log_operation_time ON inventory_log(operation_time);
