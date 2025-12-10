package com.hongchen.smartwarehouse.dto.response;

import lombok.Data;

@Data
public class DashboardStats {

    private Integer totalStock;
    private Integer todayInbound;
    private Integer todayOutbound;
    private Integer alertCount;
}


