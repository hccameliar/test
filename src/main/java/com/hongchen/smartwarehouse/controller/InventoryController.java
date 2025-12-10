package com.hongchen.smartwarehouse.controller;

import com.hongchen.smartwarehouse.common.Result;
import com.hongchen.smartwarehouse.dto.request.InboundRequest;
import com.hongchen.smartwarehouse.dto.request.OutboundRequest;
import com.hongchen.smartwarehouse.dto.request.RecommendRequest;
import com.hongchen.smartwarehouse.dto.response.InventoryLogVO;
import com.hongchen.smartwarehouse.dto.response.InventoryVO;
import com.hongchen.smartwarehouse.dto.response.RecommendVO;
import com.hongchen.smartwarehouse.service.InventoryService;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 库存与作业控制器
 * 处理库存查询、入库、出库、货位推荐等操作
 */
@RestController
@RequestMapping("/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    /**
     * 库存查询
     * 查询所有库存信息，支持按商品名称、货位号、仓库等条件过滤
     *
     * @param keyword 搜索关键词（可选），用于模糊查询商品名称或货位号
     * @param warehouseId 仓库 ID（可选），用于过滤指定仓库的库存
     * @return 库存列表
     */
    @GetMapping
    public Result<List<InventoryVO>> queryInventory(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer warehouseId) {
        List<InventoryVO> list = inventoryService.queryInventory(keyword, warehouseId);
        return Result.success(list);
    }

    /**
     * 智能货位推荐
     * 根据商品体积、仓库策略计算推荐的货位
     *
     * @param request 推荐请求，包含商品 ID、仓库 ID、数量等信息
     * @return 推荐货位信息
     */
    @PostMapping("/inbound/recommend")
    public Result<RecommendVO> recommendLocation(@RequestBody RecommendRequest request) {
        RecommendVO recommendation = inventoryService.recommendLocation(request);
        return Result.success(recommendation);
    }

    /**
     * 确认入库
     * 执行入库操作，增加库存，更新货位状态，记录操作日志
     *
     * @param request 入库请求，包含商品 ID、仓库 ID、货位号、数量等信息
     * @param operatorId 操作员 ID（从请求属性获取）
     * @return 操作结果
     */
    @PostMapping("/inbound")
    @Transactional
    public Result<Void> confirmInbound(@RequestBody InboundRequest request,
                                       @RequestAttribute(value = "userId", required = false) Integer operatorId,
                                       @RequestHeader(value = "X-User-Id", required = false) Integer headerUserId) {
        // 简化处理：如果没有登录上下文，允许通过请求头 X-User-Id 传入；再不行则使用默认 1
        Integer finalOperatorId = operatorId != null ? operatorId : (headerUserId != null ? headerUserId : 1);
        request.setOperatorId(finalOperatorId);
        inventoryService.processInbound(request);
        return Result.success(null);
    }

    /**
     * 确认出库
     * 执行出库操作，扣减库存，释放货位（如果货位已空），记录操作日志
     *
     * @param request 出库请求，包含商品 ID、仓库 ID、数量等信息
     * @param operatorId 操作员 ID（从请求属性获取）
     * @return 操作结果
     */
    @PostMapping("/outbound")
    @Transactional
    public Result<Void> confirmOutbound(@RequestBody OutboundRequest request,
                                        @RequestAttribute(value = "userId", required = false) Integer operatorId,
                                        @RequestHeader(value = "X-User-Id", required = false) Integer headerUserId) {
        Integer finalOperatorId = operatorId != null ? operatorId : (headerUserId != null ? headerUserId : 1);
        request.setOperatorId(finalOperatorId);
        inventoryService.processOutbound(request);
        return Result.success(null);
    }

    /**
     * 获取操作日志
     * 查询所有库存操作的日志记录
     *
     * @return 操作日志列表
     */
    @GetMapping("/logs")
    public Result<List<InventoryLogVO>> getLogs() {
        List<InventoryLogVO> logs = inventoryService.getOperationLogs();
        return Result.success(logs);
    }
}


