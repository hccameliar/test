package com.hongchen.smartwarehouse.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hongchen.smartwarehouse.common.GoodsCodeGenerator;
import com.hongchen.smartwarehouse.common.PageResult;
import com.hongchen.smartwarehouse.dto.request.GoodsDTO;
import com.hongchen.smartwarehouse.dto.response.GoodsVO;
import com.hongchen.smartwarehouse.entity.Goods;
import com.hongchen.smartwarehouse.mapper.GoodsMapper;
import com.hongchen.smartwarehouse.service.GoodsService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class GoodsServiceImpl implements GoodsService {

    @Autowired
    private GoodsMapper goodsMapper;

    @Autowired
    private GoodsCodeGenerator goodsCodeGenerator;

    @Override
    public PageResult<GoodsVO> getGoodsList(String keyword, Integer page, Integer pageSize) {
        // 构建分页对象
        Page<Goods> pageObj = new Page<>(page, pageSize);
        
        // 构建查询条件
        LambdaQueryWrapper<Goods> queryWrapper = new LambdaQueryWrapper<>();
        
        // 如果提供了关键词，按商品名称或商品编码模糊查询
        if (keyword != null && !keyword.isEmpty()) {
            queryWrapper.and(q -> q
                .like(Goods::getGoodsName, keyword)
                .or()
                .like(Goods::getGoodsCode, keyword)
            );
        }
        
        // 按创建时间倒序排列
        queryWrapper.orderByDesc(Goods::getCreateTime);
        
        // 执行分页查询
        Page<Goods> resultPage = goodsMapper.selectPage(pageObj, queryWrapper);
        
        // 转换为VO对象
        List<GoodsVO> voList = resultPage.getRecords().stream()
            .map(this::convertToVO)
            .collect(Collectors.toList());
        
        return new PageResult<>(resultPage.getTotal(), voList);
    }

    @Override
    public void addGoods(GoodsDTO goodsDTO) {
        // 参数验证
        if (goodsDTO == null) {
            throw new IllegalArgumentException("商品信息不能为空");
        }
        if (goodsDTO.getGoodsName() == null || goodsDTO.getGoodsName().trim().isEmpty()) {
            throw new IllegalArgumentException("商品名称不能为空");
        }
        
        // 创建实体对象
        Goods goods = new Goods();
        BeanUtils.copyProperties(goodsDTO, goods);
        
        // 如果未提供商品编码，自动生成
        if (goods.getGoodsCode() == null || goods.getGoodsCode().trim().isEmpty()) {
            goods.setGoodsCode(goodsCodeGenerator.generateNextGoodsCode());
        }
        
        // 设置创建时间
        goods.setCreateTime(LocalDateTime.now());
        
        // 如果状态未设置，默认为active
        if (goods.getStatus() == null) {
            goods.setStatus("active");
        }
        
        // 插入数据库
        goodsMapper.insert(goods);
    }

    @Override
    public void updateGoods(GoodsDTO goodsDTO) {
        // 创建实体对象
        Goods goods = new Goods();
        BeanUtils.copyProperties(goodsDTO, goods);
        
        // 更新数据库
        goodsMapper.updateById(goods);
    }

    @Override
    public void deleteGoods(Integer id) {
        // 根据ID删除商品
        goodsMapper.deleteById(id);
    }

    /**
     * 将Goods实体转换为GoodsVO
     */
    private GoodsVO convertToVO(Goods goods) {
        GoodsVO vo = new GoodsVO();
        BeanUtils.copyProperties(goods, vo);
        return vo;
    }
}


