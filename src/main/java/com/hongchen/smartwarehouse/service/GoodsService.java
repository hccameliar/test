package com.hongchen.smartwarehouse.service;

import com.hongchen.smartwarehouse.common.PageResult;
import com.hongchen.smartwarehouse.dto.request.GoodsDTO;
import com.hongchen.smartwarehouse.dto.response.GoodsVO;

public interface GoodsService {

    PageResult<GoodsVO> getGoodsList(String keyword, Integer page, Integer pageSize);

    void addGoods(GoodsDTO goodsDTO);

    void updateGoods(GoodsDTO goodsDTO);

    void deleteGoods(Integer id);
}


