package com.hongchen.smartwarehouse.service;

import com.hongchen.smartwarehouse.dto.request.InboundRequest;
import com.hongchen.smartwarehouse.dto.request.OutboundRequest;
import com.hongchen.smartwarehouse.dto.request.RecommendRequest;
import com.hongchen.smartwarehouse.dto.response.InventoryLogVO;
import com.hongchen.smartwarehouse.dto.response.InventoryVO;
import com.hongchen.smartwarehouse.dto.response.RecommendVO;
import java.util.List;

public interface InventoryService {

    List<InventoryVO> queryInventory(String keyword, Integer warehouseId);

    RecommendVO recommendLocation(RecommendRequest request);

    void processInbound(InboundRequest request);

    void processOutbound(OutboundRequest request);

    List<InventoryLogVO> getOperationLogs();
}


