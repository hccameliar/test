package com.hongchen.smartwarehouse.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("\"joe\".\"inventory_log\"")
public class InventoryLog {

    @TableId(type = IdType.AUTO)
    private Integer logId;
    private String operationType;
    private Integer goodsId;
    private Integer warehouseId;
    private String locationCode;
    private Integer quantityChange;
    private Integer beforeQuantity;
    private Integer afterQuantity;
    private Integer operatorId;
    private LocalDateTime operationTime;
    private String remark;
}


