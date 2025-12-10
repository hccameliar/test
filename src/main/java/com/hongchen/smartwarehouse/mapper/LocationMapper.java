package com.hongchen.smartwarehouse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hongchen.smartwarehouse.entity.StorageLocation;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface LocationMapper extends BaseMapper<StorageLocation> {

    // 查询可用的存储位置
    @Select("SELECT * FROM storage_location WHERE warehouse_id = #{warehouseId} AND remaining_capacity > 0")
    List<StorageLocation> findAvailableLocations(Integer warehouseId);
}


