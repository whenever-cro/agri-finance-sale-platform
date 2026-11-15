package com.rongxiaotong.mapper;

import com.rongxiaotong.entity.LoanOrder;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 融资订单表 —— 主表 loan_order。SQL 见 resources/mapper/LoanOrderMapper.xml。 */
public interface LoanOrderMapper {

    LoanOrder selectById(@Param("id") Long id);

    List<LoanOrder> selectAll();

    int insert(LoanOrder entity);

    int updateById(LoanOrder entity);

    int deleteById(@Param("id") Long id);
}
