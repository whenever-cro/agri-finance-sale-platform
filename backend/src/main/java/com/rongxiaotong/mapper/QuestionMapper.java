package com.rongxiaotong.mapper;

import com.rongxiaotong.entity.Question;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 问答表 —— 主表 question。SQL 见 resources/mapper/QuestionMapper.xml。 */
public interface QuestionMapper {

    Question selectById(@Param("id") Long id);

    List<Question> selectAll();

    int insert(Question entity);

    int updateById(Question entity);

    int deleteById(@Param("id") Long id);
}
