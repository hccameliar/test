package com.hongchen.smartwarehouse.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hongchen.smartwarehouse.dto.response.WarehouseDetailVO;
import com.hongchen.smartwarehouse.dto.response.WarehouseVO;
import com.hongchen.smartwarehouse.entity.StorageLocation;
import com.hongchen.smartwarehouse.entity.Warehouse;
import com.hongchen.smartwarehouse.mapper.LocationMapper;
import com.hongchen.smartwarehouse.mapper.WarehouseMapper;
import com.hongchen.smartwarehouse.service.WarehouseService;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class WarehouseServiceImpl implements WarehouseService {

    @Autowired
    private WarehouseMapper warehouseMapper;

    @Autowired
    private LocationMapper locationMapper;

    @Override
    public List<WarehouseVO> getWarehouseList() {
        // 查询所有仓库
        List<Warehouse> warehouses = warehouseMapper.selectList(null);
        
        // 转换为 VO 对象
        return warehouses.stream()
            .map(warehouse -> {
                WarehouseVO vo = new WarehouseVO();
                BeanUtils.copyProperties(warehouse, vo);
                return vo;
            })
            .collect(Collectors.toList());
    }

    @Override
    public WarehouseDetailVO getWarehouseDetail(Integer id) {
        // 查询仓库信息
        Warehouse warehouse = warehouseMapper.selectById(id);
        if (warehouse == null) {
            return new WarehouseDetailVO();
        }

        // 查询该仓库的所有货位
        LambdaQueryWrapper<StorageLocation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StorageLocation::getWarehouseId, id);
        List<StorageLocation> locations = locationMapper.selectList(wrapper);

        // 如果货位总容量小于仓库总容量，自动补齐一个货位，使容量之和等于仓库总容量
        double totalLocationCapacity = locations.stream()
                .mapToDouble(loc -> loc.getCapacity() == null ? 0.0 : loc.getCapacity())
                .sum();
        double warehouseTotal = warehouse.getTotalCapacity() == null ? 0.0 : warehouse.getTotalCapacity();
        double gap = warehouseTotal - totalLocationCapacity;
        if (gap > 0.0) {
            StorageLocation extra = new StorageLocation();
            extra.setWarehouseId(id);
            extra.setLocationCode("AUTO-" + (locations.size() + 1));
            extra.setCapacity(gap);
            extra.setRemainingCapacity(gap);
            extra.setCurrentGoodsNames(new java.util.ArrayList<>());
            extra.setStatus(0.0);
            locationMapper.insert(extra);
            locations.add(extra);
            totalLocationCapacity += gap;
        }

        // 根据货位实时计算仓库容量：总容量=货位容量和；已用=总容量-剩余
        double totalRemaining = locations.stream()
                .mapToDouble(loc -> {
                    if (loc.getRemainingCapacity() != null) {
                        return loc.getRemainingCapacity();
                    }
                    return loc.getCapacity() == null ? 0.0 : loc.getCapacity();
                }).sum();
        double usedCapacity = Math.max(0, totalLocationCapacity - totalRemaining);

        // 构建响应对象
        WarehouseDetailVO detail = new WarehouseDetailVO();
        detail.setWarehouseId(warehouse.getWarehouseId());
        detail.setWarehouseName(warehouse.getWarehouseName());
        detail.setTotalCapacity((int) Math.round(totalLocationCapacity));
        detail.setUsedCapacity((int) Math.round(usedCapacity));
        
        // 转换货位列表
        List<WarehouseDetailVO.LocationStatus> locationList = locations.stream()
            .map(location -> {
                WarehouseDetailVO.LocationStatus status = new WarehouseDetailVO.LocationStatus();
                status.setLocationCode(location.getLocationCode());
                status.setCapacity(location.getCapacity());
                status.setStatus(location.getStatus());
                status.setRemainingCapacity(location.getRemainingCapacity());
                status.setGoodsNames(location.getCurrentGoodsNames());
                return status;
            })
            .collect(Collectors.toList());
        
        detail.setLocations(locationList);
        return detail;
    }
}


