package com.hongchen.smartwarehouse.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hongchen.smartwarehouse.dto.request.InboundRequest;
import com.hongchen.smartwarehouse.dto.request.OutboundRequest;
import com.hongchen.smartwarehouse.dto.request.RecommendRequest;
import com.hongchen.smartwarehouse.dto.response.InventoryLogVO;
import com.hongchen.smartwarehouse.dto.response.InventoryVO;
import com.hongchen.smartwarehouse.dto.response.RecommendVO;
import com.hongchen.smartwarehouse.entity.Goods;
import com.hongchen.smartwarehouse.entity.Inventory;
import com.hongchen.smartwarehouse.entity.InventoryLog;
import com.hongchen.smartwarehouse.entity.StorageLocation;
import com.hongchen.smartwarehouse.entity.User;
import com.hongchen.smartwarehouse.entity.Warehouse;
import com.hongchen.smartwarehouse.common.BusinessException;
import com.hongchen.smartwarehouse.mapper.GoodsMapper;
import com.hongchen.smartwarehouse.mapper.InventoryLogMapper;
import com.hongchen.smartwarehouse.mapper.InventoryMapper;
import com.hongchen.smartwarehouse.mapper.LocationMapper;
import com.hongchen.smartwarehouse.mapper.UserMapper;
import com.hongchen.smartwarehouse.mapper.WarehouseMapper;
import com.hongchen.smartwarehouse.service.InventoryService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class InventoryServiceImpl implements InventoryService {

    @Autowired
    private InventoryMapper inventoryMapper;

    @Autowired
    private GoodsMapper goodsMapper;

    @Autowired
    private WarehouseMapper warehouseMapper;

    @Autowired
    private LocationMapper locationMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private InventoryLogMapper inventoryLogMapper;

    @Override
    public List<InventoryVO> queryInventory(String keyword, Integer warehouseId) {
        // 构建查询条件
        LambdaQueryWrapper<Inventory> wrapper = new LambdaQueryWrapper<>();
        
        // 按仓库过滤
        if (warehouseId != null) {
            wrapper.eq(Inventory::getWarehouseId, warehouseId);
        }
        
        // 查询库存
        List<Inventory> inventoryList = inventoryMapper.selectList(wrapper);
        
        // 转换为 VO 对象
        return inventoryList.stream()
            .map(inventory -> {
                InventoryVO vo = new InventoryVO();
                vo.setInventoryId(inventory.getInventoryId());
                vo.setGoodsId(inventory.getGoodsId());
                vo.setWarehouseId(inventory.getWarehouseId());
                vo.setQuantity(inventory.getQuantity());
                
                // 获取商品信息
                Goods goods = goodsMapper.selectById(inventory.getGoodsId());
                if (goods != null) {
                    vo.setGoodsName(goods.getGoodsName());
                }
                
                // 获取仓库信息
                Warehouse warehouse = warehouseMapper.selectById(inventory.getWarehouseId());
                if (warehouse != null) {
                    vo.setWarehouseName(warehouse.getWarehouseName());
                }
                
                // 获取货位信息
                if (inventory.getLocationId() != null) {
                    StorageLocation location = locationMapper.selectById(inventory.getLocationId());
                    if (location != null) {
                        vo.setLocationCode(location.getLocationCode());
                    }
                }
                
                // 关键词过滤
                if (keyword != null && !keyword.isEmpty()) {
                    String lowerKeyword = keyword.toLowerCase();
                    if ((vo.getGoodsName() != null && vo.getGoodsName().toLowerCase().contains(lowerKeyword)) ||
                        (vo.getLocationCode() != null && vo.getLocationCode().toLowerCase().contains(lowerKeyword))) {
                        return vo;
                    } else {
                        return null;
                    }
                }
                
                return vo;
            })
            .filter(vo -> vo != null)
            .collect(Collectors.toList());
    }

    @Override
    public RecommendVO recommendLocation(RecommendRequest request) {
        RecommendVO recommend = new RecommendVO();
        
        // 获取商品信息
        Goods goods = goodsMapper.selectById(request.getGoodsId());
        if (goods == null) {
            recommend.setRecommendedLocationCode("未找到商品");
            recommend.setReason("商品不存在");
            return recommend;
        }
        double needVolume = (goods.getVolume() == null ? 0.0 : goods.getVolume()) * request.getQuantity();

        // 查询仓库中剩余容量足够的货位
        LambdaQueryWrapper<StorageLocation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StorageLocation::getWarehouseId, request.getWarehouseId());
        List<StorageLocation> allLocations = locationMapper.selectList(wrapper);

        // 找出当前仓库已存放同一商品的货位，优先推荐
        LambdaQueryWrapper<Inventory> invWrapper = new LambdaQueryWrapper<>();
        invWrapper.eq(Inventory::getGoodsId, request.getGoodsId())
                .eq(Inventory::getWarehouseId, request.getWarehouseId())
                .isNotNull(Inventory::getLocationId);
        List<Inventory> sameGoodsInventory = inventoryMapper.selectList(invWrapper);
        java.util.Set<Integer> sameGoodsLocationIds = sameGoodsInventory.stream()
                .map(Inventory::getLocationId)
                .filter(java.util.Objects::nonNull)
                .collect(java.util.stream.Collectors.toSet());

        List<StorageLocation> candidates = allLocations.stream()
                .filter(loc -> {
                    double remaining = loc.getRemainingCapacity() == null
                            ? (loc.getCapacity() == null ? 0.0 : loc.getCapacity())
                            : loc.getRemainingCapacity();
                    return remaining >= needVolume;
                })
                .collect(Collectors.toList());
        
        if (candidates.isEmpty()) {
            recommend.setRecommendedLocationCode("无可用货位");
            recommend.setReason("仓库中没有剩余容量足够的货位");
            return recommend;
        }
        
        // 推荐策略：
        // 1) 优先已有同款商品的货位（减少分散）
        // 2) 其次选择“刚好能放下”的货位（剩余容量-需求量 越小越好）
        // 3) 占用率低的优先
        // 4) 剩余容量大的优先
        StorageLocation recommendedLocation = candidates.stream()
                .sorted((a, b) -> {
                    boolean aSame = sameGoodsLocationIds.contains(a.getLocationId());
                    boolean bSame = sameGoodsLocationIds.contains(b.getLocationId());
                    if (aSame && !bSame) return -1;
                    if (!aSame && bSame) return 1;

                    double aRemain = a.getRemainingCapacity() == null
                            ? (a.getCapacity() == null ? 0.0 : a.getCapacity())
                            : a.getRemainingCapacity();
                    double bRemain = b.getRemainingCapacity() == null
                            ? (b.getCapacity() == null ? 0.0 : b.getCapacity())
                            : b.getRemainingCapacity();

                    double aFit = aRemain - needVolume;
                    double bFit = bRemain - needVolume;
                    int fitCmp = Double.compare(aFit, bFit); // 越接近 0 越好（紧凑放置）
                    if (fitCmp != 0) return fitCmp;

                    double aOcc = a.getStatus() == null ? 0.0 : a.getStatus();
                    double bOcc = b.getStatus() == null ? 0.0 : b.getStatus();
                    int occCmp = Double.compare(aOcc, bOcc); // 占用率低优先
                    if (occCmp != 0) return occCmp;

                    return Double.compare(bRemain, aRemain); // 剩余容量大优先
                })
                .findFirst()
                .orElse(candidates.get(0));

        double recRemain = recommendedLocation.getRemainingCapacity() == null
                ? (recommendedLocation.getCapacity() == null ? 0.0 : recommendedLocation.getCapacity())
                : recommendedLocation.getRemainingCapacity();
        double recOcc = recommendedLocation.getStatus() == null ? 0.0 : recommendedLocation.getStatus();

        recommend.setRecommendedLocationCode(recommendedLocation.getLocationCode());
        recommend.setReason(String.format("满足体积需求，优先同款/紧凑放置，剩余%.2f，已用%.2f%%", recRemain, recOcc));
        
        return recommend;
    }

    @Override
    public void processInbound(InboundRequest request) {
        // 查询或创建库存记录
        LambdaQueryWrapper<Inventory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Inventory::getGoodsId, request.getGoodsId())
               .eq(Inventory::getWarehouseId, request.getWarehouseId());
        Inventory inventory = inventoryMapper.selectOne(wrapper);
        
        Integer beforeQuantity = 0;
        if (inventory == null) {
            // 创建新的库存记录
            inventory = new Inventory();
            inventory.setGoodsId(request.getGoodsId());
            inventory.setWarehouseId(request.getWarehouseId());
            inventory.setLocationId(null);
            inventory.setQuantity(request.getQuantity());
            inventory.setLastUpdate(LocalDateTime.now());
            inventoryMapper.insert(inventory);
        } else {
            // 更新现有库存
            beforeQuantity = inventory.getQuantity();
            inventory.setQuantity(inventory.getQuantity() + request.getQuantity());
            inventory.setLastUpdate(LocalDateTime.now());
            inventoryMapper.updateById(inventory);
        }
        
        // 更新货位容量与状态
        LambdaQueryWrapper<StorageLocation> locationWrapper = new LambdaQueryWrapper<>();
        locationWrapper.eq(StorageLocation::getLocationCode, request.getLocationCode())
                .eq(StorageLocation::getWarehouseId, request.getWarehouseId());
        StorageLocation location = locationMapper.selectOne(locationWrapper);
        if (location == null) {
            throw new BusinessException("货位不存在");
        }
        Goods goods = goodsMapper.selectById(request.getGoodsId());
        if (goods == null) {
            throw new BusinessException("商品不存在");
        }
        double totalVolume = (goods.getVolume() == null ? 0.0 : goods.getVolume()) * request.getQuantity();
        double remaining = location.getRemainingCapacity() == null ? location.getCapacity() : location.getRemainingCapacity();
        if (remaining < totalVolume) {
            throw new BusinessException("货位剩余容量不足");
        }
        double newRemaining = remaining - totalVolume;
        double capacity = location.getCapacity() == null ? 0.0 : location.getCapacity();
        double usedPercent = capacity > 0 ? Math.min(100.0, Math.max(0.0, ((capacity - newRemaining) / capacity) * 100)) : 0.0;

        java.util.List<String> goodsNames = location.getCurrentGoodsNames();
        if (goodsNames == null) {
            goodsNames = new java.util.ArrayList<>();
        }
        if (goods.getGoodsName() != null && !goodsNames.contains(goods.getGoodsName())) {
            goodsNames.add(goods.getGoodsName());
        }

        location.setRemainingCapacity(newRemaining);
        location.setStatus(usedPercent);
        location.setCurrentGoodsNames(goodsNames);
        locationMapper.updateById(location);

        // 绑定库存与货位
        inventory.setLocationId(location.getLocationId());
        inventoryMapper.updateById(inventory);
        
        // 记录操作日志
        InventoryLog log = new InventoryLog();
        log.setOperationType("INBOUND");
        log.setGoodsId(request.getGoodsId());
        log.setWarehouseId(request.getWarehouseId());
        log.setLocationCode(request.getLocationCode());
        log.setQuantityChange(request.getQuantity());
        log.setBeforeQuantity(beforeQuantity);
        log.setAfterQuantity(beforeQuantity + request.getQuantity());
        log.setOperatorId(request.getOperatorId());
        log.setOperationTime(LocalDateTime.now());
        log.setRemark("入库操作");
        inventoryLogMapper.insert(log);
    }

    @Override
    public void processOutbound(OutboundRequest request) {
        if (request.getQuantity() == null || request.getQuantity() <= 0) {
            throw new BusinessException("出库数量必须大于0");
        }

        // 校验货位
        LambdaQueryWrapper<StorageLocation> locationWrapper = new LambdaQueryWrapper<>();
        locationWrapper.eq(StorageLocation::getLocationCode, request.getLocationCode())
                .eq(StorageLocation::getWarehouseId, request.getWarehouseId());
        StorageLocation location = locationMapper.selectOne(locationWrapper);
        if (location == null) {
            throw new BusinessException("货位不存在");
        }

        // 查询库存记录
        LambdaQueryWrapper<Inventory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Inventory::getGoodsId, request.getGoodsId())
               .eq(Inventory::getWarehouseId, request.getWarehouseId())
               .eq(Inventory::getLocationId, location.getLocationId());
        Inventory inventory = inventoryMapper.selectOne(wrapper);
        
        if (inventory == null || inventory.getQuantity() < request.getQuantity()) {
            throw new BusinessException("库存不足，无法出库");
        }
        
        Integer beforeQuantity = inventory.getQuantity();
        inventory.setQuantity(inventory.getQuantity() - request.getQuantity());
        inventory.setLastUpdate(LocalDateTime.now());
        inventoryMapper.updateById(inventory);
        
        // 更新货位容量与状态
        Goods goods = goodsMapper.selectById(request.getGoodsId());
        double totalVolume = (goods == null || goods.getVolume() == null ? 0.0 : goods.getVolume()) * request.getQuantity();
        double remaining = location.getRemainingCapacity() == null ? location.getCapacity() : location.getRemainingCapacity();
        double newRemaining = remaining + totalVolume;
        double capacity = location.getCapacity() == null ? 0.0 : location.getCapacity();
        double usedPercent = capacity > 0 ? Math.min(100.0, Math.max(0.0, ((capacity - newRemaining) / capacity) * 100)) : 0.0;

        // 如果库存清零则移除商品名
        if (inventory.getQuantity() == 0 && goods != null && location.getCurrentGoodsNames() != null) {
            location.getCurrentGoodsNames().remove(goods.getGoodsName());
        }

        location.setRemainingCapacity(newRemaining);
        location.setStatus(usedPercent);
        locationMapper.updateById(location);
        
        // 记录操作日志
        InventoryLog log = new InventoryLog();
        log.setOperationType("OUTBOUND");
        log.setGoodsId(request.getGoodsId());
        log.setWarehouseId(request.getWarehouseId());
        log.setLocationCode(request.getLocationCode());
        log.setQuantityChange(request.getQuantity());
        log.setBeforeQuantity(beforeQuantity);
        log.setAfterQuantity(beforeQuantity - request.getQuantity());
        log.setOperatorId(request.getOperatorId());
        log.setOperationTime(LocalDateTime.now());
        log.setRemark("出库操作");
        inventoryLogMapper.insert(log);
    }

    @Override
    public List<InventoryLogVO> getOperationLogs() {
        // 查询所有操作日志
        List<InventoryLog> logs = inventoryLogMapper.selectList(null);
        
        // 转换为 VO 对象
        return logs.stream()
            .map(log -> {
                InventoryLogVO vo = new InventoryLogVO();
                vo.setLogId(log.getLogId());
                vo.setOperationType(log.getOperationType());
                vo.setQuantityChange(log.getQuantityChange());
                vo.setBeforeQuantity(log.getBeforeQuantity());
                vo.setAfterQuantity(log.getAfterQuantity());
                vo.setOperationTime(log.getOperationTime());
                
                // 获取商品名称
                Goods goods = goodsMapper.selectById(log.getGoodsId());
                if (goods != null) {
                    vo.setGoodsName(goods.getGoodsName());
                }
                
                // 获取仓库名称
                Warehouse warehouse = warehouseMapper.selectById(log.getWarehouseId());
                if (warehouse != null) {
                    vo.setWarehouseName(warehouse.getWarehouseName());
                }
                
                vo.setLocationCode(log.getLocationCode());
                
                // 获取操作员名称
                User operator = userMapper.selectById(log.getOperatorId());
                if (operator != null) {
                    vo.setOperatorName(operator.getRealName());
                }
                
                return vo;
            })
            .collect(Collectors.toList());
    }
}


