package com.hongchen.smartwarehouse.dto.response;

import java.util.List;
import lombok.Data;

@Data
public class WarehouseDetailVO {

    private Integer warehouseId;
    private String warehouseName;
    private Integer totalCapacity;
    private Integer usedCapacity;
    private List<LocationStatus> locations;

    @Data
    public static class LocationStatus {
        private String locationCode;
        /**
         * 总容量（立方米）
         */
        private Double capacity;
        /**
         * 占用率百分比
         */
        private Double status;
        /**
         * 剩余容量（立方米）
         */
        private Double remainingCapacity;
        /**
         * 存放的商品名称列表
         */
        private List<String> goodsNames;
    }
}


