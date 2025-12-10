package com.hongchen.smartwarehouse.controller;

import com.hongchen.smartwarehouse.common.PageResult;
import com.hongchen.smartwarehouse.common.Result;
import com.hongchen.smartwarehouse.dto.request.GoodsDTO;
import com.hongchen.smartwarehouse.dto.response.GoodsVO;
import com.hongchen.smartwarehouse.service.GoodsService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商品管理控制器
 * 处理商品的增删改查操作
 */
@RestController
@RequestMapping("/goods")
public class GoodsController {

    private final GoodsService goodsService;

    public GoodsController(GoodsService goodsService) {
        this.goodsService = goodsService;
    }

    /**
     * 获取商品列表（分页）
     * 支持按商品编码或名称关键词搜索
     *
     * @param keyword 搜索关键词（可选），用于模糊查询商品编码或名称
     * @param page 页码，默认为 1
     * @param pageSize 每页数量，默认为 10
     * @return 分页商品列表
     */
    @GetMapping
    public Result<PageResult<GoodsVO>> getGoodsList(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<GoodsVO> result = goodsService.getGoodsList(keyword, page, pageSize);
        return Result.success(result);
    }

    /**
     * 新增商品
     * 如果未提供商品编码，系统将自动生成（格式：G0001、G0002 等）
     *
     * @param goodsDTO 商品数据传输对象，包含商品名称、分类、规格等信息
     * @return 操作结果
     */
    @PostMapping
    public Result<Void> addGoods(@RequestBody GoodsDTO goodsDTO) {
        goodsService.addGoods(goodsDTO);
        return Result.success(null);
    }

    /**
     * 更新商品信息
     * 根据商品 ID 更新商品的各项信息
     *
     * @param id 商品 ID
     * @param goodsDTO 商品数据传输对象，包含需要更新的字段
     * @return 操作结果
     */
    @PutMapping("/{id}")
    public Result<Void> updateGoods(@PathVariable Integer id, @RequestBody GoodsDTO goodsDTO) {
        goodsDTO.setGoodsId(id);
        goodsService.updateGoods(goodsDTO);
        return Result.success(null);
    }

    /**
     * 删除商品
     * 根据商品 ID 删除对应的商品记录
     *
     * @param id 商品 ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteGoods(@PathVariable Integer id) {
        goodsService.deleteGoods(id);
        return Result.success(null);
    }
}


