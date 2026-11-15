package com.rongxiaotong.service;

import java.util.Map;
import com.rongxiaotong.dto.AuditDecisionDTO;

/** Audit服务 —— 业务逻辑层，方法由《概要设计说明书》3.3 接口清单生成。 */
public interface AuditService {

    /** 待审列表接口 —— GET /api/audit/pending */
    Object listAuditPending(Map<String, Object> query);

    /** 审核详情接口 —— GET /api/audit/{applyId} */
    Object getAudit(Long applyid, Map<String, Object> query);

    /** 风控信息接口 —— GET /api/audit/{applyId}/risk */
    Object getAuditRisk(Long applyid, Map<String, Object> query);

    /** 审核决策提交接口 —— POST /api/audit/{applyId}/decision */
    Object decision(Long applyid, AuditDecisionDTO body);

    /** 审核记录查询接口 —— GET /api/audit/records */
    Object listAuditRecords(Map<String, Object> query);
}
