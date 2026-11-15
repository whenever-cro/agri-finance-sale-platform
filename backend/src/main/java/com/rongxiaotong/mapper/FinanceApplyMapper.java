package com.rongxiaotong.mapper;

import com.rongxiaotong.entity.FinanceApply;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 融资申请表 —— 主表 finance_apply，另负责 finance_material。SQL 见 resources/mapper/FinanceApplyMapper.xml。 */
public interface FinanceApplyMapper {

    FinanceApply selectById(@Param("id") Long id);

    List<FinanceApply> selectAll();

    int insert(FinanceApply entity);

    int updateById(FinanceApply entity);

    int deleteById(@Param("id") Long id);
}
