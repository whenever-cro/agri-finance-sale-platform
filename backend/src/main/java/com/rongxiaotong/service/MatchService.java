package com.rongxiaotong.service;

import java.util.Map;

/** Match服务 —— 业务逻辑层，方法由《概要设计说明书》3.3 接口清单生成。 */
public interface MatchService {

    /** 授信评估发起接口 —— POST /api/match/evaluate/{applyId} */
    Object evaluate(Long applyid, Map<String, Object> body);

    /** 联合贷款匹配接口 —— GET /api/match/recommend/{applyId} */
    Object getMatchRecommend(Long applyid, Map<String, Object> query);

    /** 联合组确认接口 —— POST /api/match/{groupId}/confirm */
    Object confirm(Long groupid, Map<String, Object> body);

    /** 匹配结果查询接口 —— GET /api/match/result/{applyId} */
    Object getMatchResult(Long applyid, Map<String, Object> query);
}
