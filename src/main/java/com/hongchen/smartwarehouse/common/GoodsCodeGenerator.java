package com.hongchen.smartwarehouse.common;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hongchen.smartwarehouse.entity.Goods;
import com.hongchen.smartwarehouse.mapper.GoodsMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 商品编码生成器
 * 格式: G + 4位数字 (G0001, G0002, ..., G9999)
 */
@Component
public class GoodsCodeGenerator {

    @Autowired
    private GoodsMapper goodsMapper;

    /**
     * 生成下一个商品编码
     * @return 商品编码，格式为 G + 4位数字
     */
    public String generateNextGoodsCode() {
        // 查询最大的商品编码
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Goods::getGoodsCode)
               .last("LIMIT 1");
        
        Goods lastGoods = goodsMapper.selectOne(wrapper);
        
        int nextNumber = 1;
        if (lastGoods != null && lastGoods.getGoodsCode() != null) {
            String lastCode = lastGoods.getGoodsCode();
            // 提取编码中的数字部分
            if (lastCode.startsWith("G") && lastCode.length() == 5) {
                try {
                    int lastNumber = Integer.parseInt(lastCode.substring(1));
                    nextNumber = lastNumber + 1;
                } catch (NumberFormatException e) {
                    nextNumber = 1;
                }
            }
        }
        
        // 检查是否超过最大值 (G9999)
        if (nextNumber > 9999) {
            throw new RuntimeException("商品编码已达到最大值 (G9999)，无法继续生成");
        }
        
        // 格式化为 G + 4位数字
        return String.format("G%04d", nextNumber);
    }

    /**
     * 生成指定数量的商品编码
     * @param count 数量
     * @return 商品编码列表
     */
    public java.util.List<String> generateGoodsCodes(int count) {
        java.util.List<String> codes = new java.util.ArrayList<>();
        for (int i = 0; i < count; i++) {
            codes.add(generateNextGoodsCode());
        }
        return codes;
    }
}
