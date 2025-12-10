package com.hongchen.smartwarehouse.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hongchen.smartwarehouse.dto.response.ChartsData;
import com.hongchen.smartwarehouse.dto.response.DashboardStats;
import com.hongchen.smartwarehouse.entity.Goods;
import com.hongchen.smartwarehouse.entity.Inventory;
import com.hongchen.smartwarehouse.entity.InboundRecord;
import com.hongchen.smartwarehouse.entity.OutboundRecord;
import com.hongchen.smartwarehouse.entity.Warehouse;
import com.hongchen.smartwarehouse.mapper.GoodsMapper;
import com.hongchen.smartwarehouse.mapper.InventoryMapper;
import com.hongchen.smartwarehouse.mapper.InboundMapper;
import com.hongchen.smartwarehouse.mapper.OutboundMapper;
import com.hongchen.smartwarehouse.mapper.WarehouseMapper;
import com.hongchen.smartwarehouse.service.DashboardService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DashboardServiceImpl implements DashboardService {

    @Autowired
    private InventoryMapper inventoryMapper;

    @Autowired
    private InboundMapper inboundMapper;

    @Autowired
    private OutboundMapper outboundMapper;

    @Autowired
    private GoodsMapper goodsMapper;

    @Autowired
    private WarehouseMapper warehouseMapper;

    @Override
    public DashboardStats getDashboardStats() {
        DashboardStats stats = new DashboardStats();
        
        // 计算总库存（所有商品的库存总和）
        List<Inventory> allInventory = inventoryMapper.selectList(null);
        Integer totalStock = allInventory.stream()
            .mapToInt(Inventory::getQuantity)
            .sum();
        stats.setTotalStock(totalStock);
        
        // 计算今日入库数量
        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);
        
        LambdaQueryWrapper<InboundRecord> inboundWrapper = new LambdaQueryWrapper<>();
        inboundWrapper.between(InboundRecord::getInboundTime, todayStart, todayEnd);
        List<InboundRecord> todayInboundRecords = inboundMapper.selectList(inboundWrapper);
        Integer todayInbound = todayInboundRecords.stream()
            .mapToInt(InboundRecord::getQuantity)
            .sum();
        stats.setTodayInbound(todayInbound);
        
        // 计算今日出库数量
        LambdaQueryWrapper<OutboundRecord> outboundWrapper = new LambdaQueryWrapper<>();
        outboundWrapper.between(OutboundRecord::getOutboundTime, todayStart, todayEnd);
        List<OutboundRecord> todayOutboundRecords = outboundMapper.selectList(outboundWrapper);
        Integer todayOutbound = todayOutboundRecords.stream()
            .mapToInt(OutboundRecord::getQuantity)
            .sum();
        stats.setTodayOutbound(todayOutbound);
        
        // 计算预警数量（库存低于最小库存的商品数量）
        List<Goods> allGoods = goodsMapper.selectList(null);
        Integer alertCount = 0;
        for (Goods goods : allGoods) {
            Integer currentQuantity = allInventory.stream()
                .filter(inv -> inv.getGoodsId().equals(goods.getGoodsId()))
                .mapToInt(Inventory::getQuantity)
                .sum();
            if (currentQuantity < goods.getMinStock()) {
                alertCount++;
            }
        }
        stats.setAlertCount(alertCount);
        
        return stats;
    }

    @Override
    public ChartsData getChartsData() {
        ChartsData chartsData = new ChartsData();
        
        // 预加载数据
        List<Goods> allGoods = goodsMapper.selectList(null);
        Map<Integer, Goods> goodsMap = allGoods.stream()
                .collect(Collectors.toMap(Goods::getGoodsId, g -> g));
        List<Inventory> allInventory = inventoryMapper.selectList(null);
        List<Warehouse> allWarehouses = warehouseMapper.selectList(null);
        Map<Integer, String> warehouseNameMap = allWarehouses.stream()
                .collect(Collectors.toMap(Warehouse::getWarehouseId, Warehouse::getWarehouseName));

        // 分类分布：按库存数量汇总（而非商品数）
        Map<String, Integer> categoryQtyMap = new HashMap<>();
        for (Inventory inv : allInventory) {
            Goods g = goodsMap.get(inv.getGoodsId());
            String category = g != null && g.getCategory() != null ? g.getCategory() : "未分类";
            categoryQtyMap.put(category, categoryQtyMap.getOrDefault(category, 0) + inv.getQuantity());
        }
        List<ChartsData.CategoryDistribution> categoryDistribution = categoryQtyMap.entrySet().stream()
                .map(e -> {
                    ChartsData.CategoryDistribution dist = new ChartsData.CategoryDistribution();
                    dist.setCategory(e.getKey());
                    dist.setCount(e.getValue());
                    return dist;
                })
                .collect(Collectors.toList());
        chartsData.setCategoryDistribution(categoryDistribution);

        // 仓库库存分布：按仓库汇总库存数量
        Map<Integer, Integer> warehouseQtyMap = new HashMap<>();
        for (Inventory inv : allInventory) {
            warehouseQtyMap.put(inv.getWarehouseId(),
                    warehouseQtyMap.getOrDefault(inv.getWarehouseId(), 0) + inv.getQuantity());
        }
        List<ChartsData.WarehouseDistribution> warehouseDistribution = warehouseQtyMap.entrySet().stream()
                .map(e -> {
                    ChartsData.WarehouseDistribution dist = new ChartsData.WarehouseDistribution();
                    dist.setWarehouseName(warehouseNameMap.getOrDefault(e.getKey(), "未命名仓库"));
                    dist.setTotalStock(e.getValue());
                    return dist;
                })
                .collect(Collectors.toList());
        chartsData.setWarehouseDistribution(warehouseDistribution);
        
        return chartsData;
    }
}


