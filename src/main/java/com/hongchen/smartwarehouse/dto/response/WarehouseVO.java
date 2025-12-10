package com.hongchen.smartwarehouse.dto.response;

import lombok.Data;

@Data
public class WarehouseVO {

    private Integer warehouseId;
    private String warehouseCode;
    private String warehouseName;
    private String location;
    private Integer totalCapacity;
    private Integer usedCapacity;
    private String status;
}


