package com.hongchen.smartwarehouse.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName(value = "\"joe\".\"storage_location\"", autoResultMap = true)
public class StorageLocation {

    @TableId(type = IdType.AUTO)
    private Integer locationId;
    private Integer warehouseId;
    private String locationCode;
    /**
     * 货位总容量（立方米）
     */
    private Double capacity;
    /**
     * 当前剩余容量（立方米）
     */
    private Double remainingCapacity;
    /**
     * 货位中存放的商品名称列表
     */
    @com.baomidou.mybatisplus.annotation.TableField(typeHandler = com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler.class)
    private java.util.List<String> currentGoodsNames;
    /**
     * 占用率百分比，0-100
     */
    private Double status;
    private LocalDateTime createTime;
}


