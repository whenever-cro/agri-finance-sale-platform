package com.rongxiaotong.service;

import java.util.Map;

/** Expert服务 —— 业务逻辑层，方法由《概要设计说明书》3.3 接口清单生成。 */
public interface ExpertService {

    /** 专家列表接口 —— GET /api/expert */
    Object listExpert(Map<String, Object> query);

    /** 专家详情接口 —— GET /api/expert/{id} */
    Object getExpert(Long id, Map<String, Object> query);
}
