package com.rongxiaotong.mapper;

import com.rongxiaotong.entity.RepaymentPlan;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 还款计划表 —— 主表 repayment_plan。SQL 见 resources/mapper/RepaymentMapper.xml。 */
public interface RepaymentMapper {

    RepaymentPlan selectById(@Param("id") Long id);

    List<RepaymentPlan> selectAll();

    int insert(RepaymentPlan entity);

    int updateById(RepaymentPlan entity);

    int deleteById(@Param("id") Long id);
}
