package com.hongchen.smartwarehouse.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("\"joe\".\"outbound_record\"")
public class OutboundRecord {

    @TableId(type = IdType.AUTO)
    private Integer recordId;
    private Integer goodsId;
    private Integer warehouseId;
    private String locationCode;
    private Integer quantity;
    private Integer operatorId;
    private String status;
    private LocalDateTime outboundTime;
}


