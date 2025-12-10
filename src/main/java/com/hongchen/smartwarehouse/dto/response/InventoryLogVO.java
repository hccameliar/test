package com.hongchen.smartwarehouse.dto.response;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class InventoryLogVO {

    private Integer logId;
    private String operationType;
    private String goodsName;
    private String warehouseName;
    private String locationCode;
    private Integer quantityChange;
    private Integer beforeQuantity;
    private Integer afterQuantity;
    private String operatorName;
    private LocalDateTime operationTime;
}


