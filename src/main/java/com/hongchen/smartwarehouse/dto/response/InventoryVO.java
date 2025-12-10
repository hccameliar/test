package com.hongchen.smartwarehouse.dto.response;

import lombok.Data;

@Data
public class InventoryVO {

    private Integer inventoryId;
    private Integer goodsId;
    private String goodsName;
    private Integer warehouseId;
    private String warehouseName;
    private String locationCode;
    private Integer quantity;
}



