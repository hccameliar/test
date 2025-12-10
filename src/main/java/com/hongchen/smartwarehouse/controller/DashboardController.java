package com.hongchen.smartwarehouse.controller;

import com.hongchen.smartwarehouse.common.Result;
import com.hongchen.smartwarehouse.dto.response.ChartsData;
import com.hongchen.smartwarehouse.dto.response.DashboardStats;
import com.hongchen.smartwarehouse.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 仪表盘控制器
 * 提供首页统计数据和图表数据
 */
@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    /**
     * 获取仪表盘统计数据
     * 返回首页顶部的统计卡片数据，包括总库存、今日入库、今日出库、预警数量等
     *
     * @return 统计数据对象
     */
    @GetMapping("/stats")
    public Result<DashboardStats> getStats() {
        DashboardStats stats = dashboardService.getDashboardStats();
        return Result.success(stats);
    }

    /**
     * 获取图表数据
     * 返回分类占比和仓库库存分布的图表数据
     *
     * @return 图表数据对象，包含分类分布和仓库分布
     */
    @GetMapping("/charts")
    public Result<ChartsData> getChartsData() {
        ChartsData chartsData = dashboardService.getChartsData();
        return Result.success(chartsData);
    }
}


