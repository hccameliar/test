package com.hongchen.smartwarehouse.service;

import com.hongchen.smartwarehouse.dto.response.ChartsData;
import com.hongchen.smartwarehouse.dto.response.DashboardStats;

public interface DashboardService {

    DashboardStats getDashboardStats();

    ChartsData getChartsData();
}


