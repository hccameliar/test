package com.hongchen.smartwarehouse.dto.response;

import lombok.Data;

@Data
public class StorageLocationVO {

    private Integer locationId;
    private String locationCode;
    private Double capacity;
    /** 剩余容量（立方米） */
    private Double remainingCapacity;
    /** 占用率百分比（0-100） */
    private Double status;
    /** 存放的商品名称列表 */
    private java.util.List<String> goodsNames;
}


