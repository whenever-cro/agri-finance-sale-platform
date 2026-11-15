package com.rongxiaotong.mapper;

import com.rongxiaotong.entity.Expert;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 专家表 —— 主表 expert。SQL 见 resources/mapper/ExpertMapper.xml。 */
public interface ExpertMapper {

    Expert selectById(@Param("id") Long id);

    List<Expert> selectAll();

    int insert(Expert entity);

    int updateById(Expert entity);

    int deleteById(@Param("id") Long id);
}
