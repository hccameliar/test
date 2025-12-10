package com.hongchen.smartwarehouse.dto.request;

import lombok.Data;

@Data
public class RecommendRequest {

    private Integer goodsId;
    private Integer warehouseId;
    private Integer quantity;
}


