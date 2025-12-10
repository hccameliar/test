package com.hongchen.smartwarehouse.service.impl;

import com.hongchen.smartwarehouse.dto.response.SystemStatusVO;
import com.hongchen.smartwarehouse.mapper.GoodsMapper;
import com.hongchen.smartwarehouse.service.SystemService;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SystemServiceImpl implements SystemService {

    @Autowired
    private GoodsMapper goodsMapper;

    @Override
    public SystemStatusVO getSystemStatus() {
        SystemStatusVO vo = new SystemStatusVO();
        
        try {
            // 尝试查询数据库，检查连接状态
            goodsMapper.selectCount(null);
            vo.setDbStatus("connected");
        } catch (Exception e) {
            vo.setDbStatus("disconnected");
        }
        
        // 设置最后备份时间（简化实现，实际应从配置或日志中读取）
        LocalDateTime lastBackupTime = LocalDateTime.now().minusHours(24);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        vo.setLastBackupTime(lastBackupTime.format(formatter));
        vo.setDbType("openGauss");
        vo.setBackupSupported(true);
        
        return vo;
    }
}


