package com.hongchen.smartwarehouse.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("\"joe\".\"warehouse\"")
public class Warehouse {

    @TableId(type = IdType.AUTO)
    private Integer warehouseId;
    private String warehouseCode;
    private String warehouseName;
    private String location;
    private Integer managerId;
    private Integer totalCapacity;
    private Integer usedCapacity;
    private String status;
    private LocalDateTime createTime;
}


