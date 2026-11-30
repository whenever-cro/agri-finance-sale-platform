package com.rongxiaotong.mapper;

import com.rongxiaotong.entity.FinanceMaterial;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 融资申请资料表 —— 主表 finance_material。SQL 见 resources/mapper/FinanceMaterialMapper.xml。 */
public interface FinanceMaterialMapper {

    FinanceMaterial selectById(@Param("id") Long id);

    List<FinanceMaterial> selectAll();

    int insert(FinanceMaterial entity);

    int updateById(FinanceMaterial entity);

    int deleteById(@Param("id") Long id);
}
