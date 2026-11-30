package com.rongxiaotong.mapper;

import com.rongxiaotong.entity.PurchaseResponse;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 采购需求响应表 —— 主表 purchase_response。SQL 见 resources/mapper/PurchaseResponseMapper.xml。 */
public interface PurchaseResponseMapper {

    PurchaseResponse selectById(@Param("id") Long id);

    List<PurchaseResponse> selectAll();

    int insert(PurchaseResponse entity);

    int updateById(PurchaseResponse entity);

    int deleteById(@Param("id") Long id);
}
