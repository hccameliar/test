package com.hongchen.smartwarehouse.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("\"joe\".\"inventory\"")
public class Inventory {

    @TableId(type = IdType.AUTO)
    private Integer inventoryId;
    private Integer goodsId;
    private Integer warehouseId;
    private Integer locationId;
    private Integer quantity;
    private LocalDateTime lastUpdate;
}


