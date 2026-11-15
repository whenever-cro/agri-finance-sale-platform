package com.rongxiaotong.mapper;

import com.rongxiaotong.entity.Cart;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 购物车表 —— 主表 cart。SQL 见 resources/mapper/CartMapper.xml。 */
public interface CartMapper {

    Cart selectById(@Param("id") Long id);

    List<Cart> selectAll();

    int insert(Cart entity);

    int updateById(Cart entity);

    int deleteById(@Param("id") Long id);
}
