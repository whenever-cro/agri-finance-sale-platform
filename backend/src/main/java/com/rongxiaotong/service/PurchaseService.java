package com.rongxiaotong.service;

import java.util.Map;

/** Purchase服务 —— 业务逻辑层，方法由《概要设计说明书》3.3 接口清单生成。 */
public interface PurchaseService {

    /** 采购需求发布接口 —— POST /api/purchase */
    Object purchase(Map<String, Object> body);

    /** 采购需求浏览接口 —— GET /api/purchase */
    Object listPurchase(Map<String, Object> query);

    /** 智能匹配推送接口 —— GET /api/purchase/{id}/match */
    Object getPurchaseMatch(Long id, Map<String, Object> query);

    /** 需求响应接口 —— POST /api/purchase/{id}/respond */
    Object respond(Long id, Map<String, Object> body);

    /** 需求报价列表 —— GET /api/purchase/{id}/responses */
    Object listResponses(Long id, Map<String, Object> query);

    /** 采纳报价 —— PUT /api/purchase/{id}/responses/{responseId}/adopt */
    Object adoptResponse(Long id, Long responseId, Map<String, Object> body);

    /** 关闭采购需求 —— PUT /api/purchase/{id}/close */
    Object closePurchase(Long id);
}
