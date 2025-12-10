package com.hongchen.smartwarehouse.dto.request;

import lombok.Data;

@Data
public class InboundRequest {

    private Integer goodsId;
    private Integer warehouseId;
    private String locationCode;
    private Integer quantity;
    private Integer operatorId;
}



