package com.rongxiaotong.mapper;

import com.rongxiaotong.entity.ShopOrder;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 订单表 —— 主表 shop_order，另负责 order_item。SQL 见 resources/mapper/OrderMapper.xml。 */
public interface OrderMapper {

    ShopOrder selectById(@Param("id") Long id);

    List<ShopOrder> selectAll();

    int insert(ShopOrder entity);

    int updateById(ShopOrder entity);

    int deleteById(@Param("id") Long id);
}
