package com.rongxiaotong.mapper;

import com.rongxiaotong.entity.KnowledgeArticle;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 知识文章表 —— 主表 knowledge_article。SQL 见 resources/mapper/KnowledgeMapper.xml。 */
public interface KnowledgeMapper {

    KnowledgeArticle selectById(@Param("id") Long id);

    List<KnowledgeArticle> selectAll();

    int insert(KnowledgeArticle entity);

    int updateById(KnowledgeArticle entity);

    int deleteById(@Param("id") Long id);
}
