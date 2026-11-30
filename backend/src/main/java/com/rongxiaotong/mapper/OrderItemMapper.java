package com.rongxiaotong.mapper;

import com.rongxiaotong.entity.OrderItem;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 订单明细表 —— 主表 order_item。SQL 见 resources/mapper/OrderItemMapper.xml。 */
public interface OrderItemMapper {

    OrderItem selectById(@Param("id") Long id);

    List<OrderItem> selectAll();

    int insert(OrderItem entity);

    int updateById(OrderItem entity);

    int deleteById(@Param("id") Long id);
}
