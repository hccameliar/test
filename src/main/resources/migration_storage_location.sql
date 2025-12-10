-- 迁移脚本：货位容量/状态/商品名重构
-- 说明：
-- 1) 不修改原有初始化脚本，仅新增迁移 SQL。
-- 2) 目标结构：
--    - remaining_capacity: 剩余容量
--    - current_goods_names: JSON 数组记录商品名
--    - status: 占用率百分比 (0-100)
--    - 去掉 current_goods_id
-- 3) 自动按现有库存体积回算占用率与剩余容量，并同步仓库总容量/已用容量。

-- 1. 扩展列并调整类型
ALTER TABLE storage_location
  ADD COLUMN IF NOT EXISTS remaining_capacity NUMERIC(10,2),
  ADD COLUMN IF NOT EXISTS current_goods_names TEXT,
  ALTER COLUMN status TYPE NUMERIC(5,2)
    USING (
      CASE
        WHEN status ~ '^[0-9]+(\\.[0-9]+)?$' THEN status::NUMERIC
        WHEN lower(status) = 'occupied' THEN 100
        WHEN lower(status) = 'available' THEN 0
        WHEN lower(status) = 'empty' THEN 0
        ELSE 0
      END
    ),
  ALTER COLUMN status SET DEFAULT 0;

-- 2. 移除旧的 current_goods_id
ALTER TABLE storage_location
  DROP COLUMN IF EXISTS current_goods_id;

-- 3. 初始填充剩余容量（若为空则等于总容量）
UPDATE storage_location
SET remaining_capacity = COALESCE(remaining_capacity, capacity);

-- 4. 基于库存与商品体积回算货位已用体积、剩余容量与占用率
WITH used_volume AS (
  SELECT
    i.location_id,
    SUM(COALESCE(g.volume, 0) * COALESCE(i.quantity, 0)) AS used_vol
  FROM inventory i
  JOIN goods g ON i.goods_id = g.goods_id
  WHERE i.location_id IS NOT NULL
  GROUP BY i.location_id
)
UPDATE storage_location sl
SET
  remaining_capacity = GREATEST(0, COALESCE(sl.capacity, 0) - COALESCE(uv.used_vol, 0)),
  status = CASE
             WHEN COALESCE(sl.capacity, 0) > 0
               THEN ROUND( (COALESCE(uv.used_vol, 0) / sl.capacity) * 100, 2)
             ELSE 0
           END
FROM used_volume uv
WHERE sl.location_id = uv.location_id;

-- 5. 基于库存聚合填充 current_goods_names（JSON 数组字符串）
WITH goods_names AS (
  SELECT
    i.location_id,
    concat(
      '[',
      string_agg('"' || replace(g.goods_name, '"', '\"') || '"', ',' ORDER BY g.goods_name),
      ']'
    ) AS names_json
  FROM inventory i
  JOIN goods g ON i.goods_id = g.goods_id
  WHERE i.location_id IS NOT NULL
  GROUP BY i.location_id
)
UPDATE storage_location sl
SET current_goods_names = COALESCE(gn.names_json, '[]')
FROM goods_names gn
WHERE sl.location_id = gn.location_id;

-- 6. 同步仓库总容量与已用容量（以货位汇总为准）
WITH agg AS (
  SELECT
    warehouse_id,
    SUM(COALESCE(capacity, 0)) AS total_capacity,
    SUM(COALESCE(capacity, 0) - COALESCE(remaining_capacity, 0)) AS used_capacity
  FROM storage_location
  GROUP BY warehouse_id
)
UPDATE warehouse w
SET total_capacity = COALESCE(a.total_capacity, 0),
    used_capacity   = COALESCE(a.used_capacity, 0)
FROM agg a
WHERE w.warehouse_id = a.warehouse_id;

-- 7. 防御性处理：没有货位数据的仓库容量置 0
UPDATE warehouse w
SET total_capacity = 0, used_capacity = 0
WHERE NOT EXISTS (SELECT 1 FROM storage_location sl WHERE sl.warehouse_id = w.warehouse_id);

