package com.rongxiaotong.mapper;

import com.rongxiaotong.entity.Answer;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 回复表 —— 主表 answer。SQL 见 resources/mapper/AnswerMapper.xml。 */
public interface AnswerMapper {

    Answer selectById(@Param("id") Long id);

    List<Answer> selectAll();

    int insert(Answer entity);

    int updateById(Answer entity);

    int deleteById(@Param("id") Long id);
}
