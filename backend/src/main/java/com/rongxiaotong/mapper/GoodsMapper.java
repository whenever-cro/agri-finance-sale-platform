package com.rongxiaotong.mapper;

import com.rongxiaotong.entity.Goods;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 商品表 —— 主表 goods。SQL 见 resources/mapper/GoodsMapper.xml。 */
public interface GoodsMapper {

    Goods selectById(@Param("id") Long id);

    List<Goods> selectAll();

    int insert(Goods entity);

    int updateById(Goods entity);

    int deleteById(@Param("id") Long id);
}
