package com.rongxiaotong.service;

import java.util.Map;

/** Loan服务 —— 业务逻辑层，方法由《概要设计说明书》3.3 接口清单生成。 */
public interface LoanService {

    /** 放款登记接口 —— POST /api/loan/disburse */
    Object disburse(Map<String, Object> body);

    /** 放款进度查询接口 —— GET /api/loan/{applyId}/progress */
    Object getLoanProgress(Long applyid, Map<String, Object> query);

    /** 还款计划查询接口 —— GET /api/loan/{applyId}/repayment */
    Object getLoanRepayment(Long applyid, Map<String, Object> query);

    /** 按期还款登记 —— POST /api/loan/{applyId}/repay（参数 planId） */
    Object repay(Long applyid, Map<String, Object> body);

    /** 融资订单管理接口 —— GET /api/loan/admin/list */
    Object listAdminList(Map<String, Object> query);

    /** 待放款申请列表 —— GET /api/loan/pending */
    Object listPending(Map<String, Object> query);
}
