package com.rongxiaotong.mapper;

import com.rongxiaotong.entity.PurchaseDemand;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 采购需求表 —— 主表 purchase_demand，另负责 purchase_response。SQL 见 resources/mapper/PurchaseMapper.xml。 */
public interface PurchaseMapper {

    PurchaseDemand selectById(@Param("id") Long id);

    List<PurchaseDemand> selectAll();

    int insert(PurchaseDemand entity);

    int updateById(PurchaseDemand entity);

    int deleteById(@Param("id") Long id);
}
