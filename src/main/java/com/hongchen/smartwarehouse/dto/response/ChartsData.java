package com.hongchen.smartwarehouse.dto.response;

import java.util.List;
import lombok.Data;

@Data
public class ChartsData {

    private List<CategoryDistribution> categoryDistribution;
    private List<WarehouseDistribution> warehouseDistribution;

    @Data
    public static class CategoryDistribution {
        private String category;
        private Integer count;
    }

    @Data
    public static class WarehouseDistribution {
        private String warehouseName;
        private Integer totalStock;
    }
}


