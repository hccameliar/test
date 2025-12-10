package com.hongchen.smartwarehouse.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("\"joe\".\"goods\"")
public class Goods {

    @TableId(type = IdType.AUTO)
    private Integer goodsId;
    private String goodsCode;
    private String goodsName;
    private String category;
    private String specification;
    private String unit;
    private Double volume;
    private Double weight;
    private Integer minStock;
    private Integer maxStock;
    private String status;
    private LocalDateTime createTime;
}


