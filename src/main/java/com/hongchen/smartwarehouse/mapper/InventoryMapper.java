package com.hongchen.smartwarehouse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hongchen.smartwarehouse.entity.Inventory;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface InventoryMapper extends BaseMapper<Inventory> {

    // 查询所有库存
    @Select("SELECT * FROM inventory")
    List<Inventory> selectAll();
}


