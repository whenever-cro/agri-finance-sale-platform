package com.rongxiaotong.mapper;

import com.rongxiaotong.entity.Goods;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 商品表 —— 主表 goods。SQL 见 resources/mapper/GoodsMapper.xml。 */
public interface GoodsMapper {

    Goods selectById(@Param("id") Long id);

    List<Goods> selectAll();

    List<Goods> selectPage(@Param("keyword") String keyword,
                           @Param("category") String category,
                           @Param("status") Integer status,
                           @Param("sellerId") Long sellerId,
                           @Param("orderBy") String orderBy,
                           @Param("offset") int offset,
                           @Param("size") int size);

    long countPage(@Param("keyword") String keyword,
                   @Param("category") String category,
                   @Param("status") Integer status,
                   @Param("sellerId") Long sellerId);

    int insert(Goods entity);

    int updateById(Goods entity);

    int deleteById(@Param("id") Long id);
}
