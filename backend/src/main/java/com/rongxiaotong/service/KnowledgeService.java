package com.rongxiaotong.service;

import java.util.Map;

/** Knowledge服务 —— 业务逻辑层，方法由《概要设计说明书》3.3 接口清单生成。 */
public interface KnowledgeService {

    /** 文章发布接口 —— POST /api/knowledge */
    Object knowledge(Map<String, Object> body);

    /** 分类列表接口 —— GET /api/knowledge/categories */
    Object listKnowledgeCategories(Map<String, Object> query);

    /** 文章浏览接口 —— GET /api/knowledge */
    Object listKnowledge(Map<String, Object> query);

    /** 文章详情接口 —— GET /api/knowledge/{id} */
    Object getKnowledge(Long id, Map<String, Object> query);

    /** 文章编辑接口 —— PUT /api/knowledge/{id} */
    Object updateKnowledge(Long id, Map<String, Object> body);

    /** 文章上下架接口 —— PUT /api/knowledge/{id}/status */
    Object updateKnowledgeStatus(Long id, Map<String, Object> body);

    /** 文章删除接口 —— DELETE /api/knowledge/{id} */
    Object deleteKnowledge(Long id);
}
