package com.hongchen.smartwarehouse.controller;

import com.hongchen.smartwarehouse.common.Result;
import com.hongchen.smartwarehouse.dto.response.WarehouseDetailVO;
import com.hongchen.smartwarehouse.dto.response.WarehouseVO;
import com.hongchen.smartwarehouse.service.WarehouseService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 仓库管理控制器
 * 处理仓库和货位相关的查询操作
 */
@RestController
@RequestMapping("/warehouses")
public class WarehouseController {

    private final WarehouseService warehouseService;

    public WarehouseController(WarehouseService warehouseService) {
        this.warehouseService = warehouseService;
    }

    /**
     * 获取仓库列表
     * 返回所有仓库的基本信息
     *
     * @return 仓库列表
     */
    @GetMapping
    public Result<List<WarehouseVO>> getWarehouseList() {
        List<WarehouseVO> warehouses = warehouseService.getWarehouseList();
        return Result.success(warehouses);
    }

    /**
     * 获取仓库详情及货位视图
     * 获取指定仓库的所有货位及其状态（空闲/占用）
     *
     * @param id 仓库 ID
     * @return 仓库详情，包含货位列表和使用率
     */
    @GetMapping("/{id}/locations")
    public Result<WarehouseDetailVO> getWarehouseLocations(@PathVariable Integer id) {
        WarehouseDetailVO detail = warehouseService.getWarehouseDetail(id);
        return Result.success(detail);
    }
}


