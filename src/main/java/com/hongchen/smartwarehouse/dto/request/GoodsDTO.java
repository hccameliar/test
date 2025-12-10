package com.hongchen.smartwarehouse.dto.request;

import lombok.Data;

@Data
public class GoodsDTO {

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
}


