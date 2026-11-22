package com.rongxiaotong.mapper;

import com.rongxiaotong.entity.KnowledgeArticle;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 知识文章表 —— 主表 knowledge_article。SQL 见 resources/mapper/KnowledgeMapper.xml。 */
public interface KnowledgeMapper {

    KnowledgeArticle selectById(@Param("id") Long id);

    List<KnowledgeArticle> selectAll();

    List<KnowledgeArticle> selectPage(@Param("category") String category,
                                      @Param("keyword") String keyword,
                                      @Param("status") Integer status,
                                      @Param("offset") int offset,
                                      @Param("size") int size);

    long countPage(@Param("category") String category,
                   @Param("keyword") String keyword,
                   @Param("status") Integer status);

    int incrementView(@Param("id") Long id);

    List<String> selectCategories();

    int insert(KnowledgeArticle entity);

    int updateById(KnowledgeArticle entity);

    int deleteById(@Param("id") Long id);
}
