package com.hongchen.smartwarehouse.service;

import com.hongchen.smartwarehouse.dto.response.WarehouseDetailVO;
import com.hongchen.smartwarehouse.dto.response.WarehouseVO;

import java.util.List;

public interface WarehouseService {

    List<WarehouseVO> getWarehouseList();

    WarehouseDetailVO getWarehouseDetail(Integer id);
}


