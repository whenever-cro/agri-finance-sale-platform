package com.rongxiaotong.service;

import java.util.Map;
import com.rongxiaotong.dto.FinanceApplyDTO;

/** Finance服务 —— 业务逻辑层，方法由《概要设计说明书》3.3 接口清单生成。 */
public interface FinanceService {

    /** 融资申请提交接口 —— POST /api/finance/apply */
    Object apply(FinanceApplyDTO body);

    /** 申请资料上传接口 —— POST /api/finance/{id}/materials */
    Object createMaterials(Long id, Map<String, Object> body);

    /** 申请记录查询接口 —— GET /api/finance/list */
    Object listFinanceList(Map<String, Object> query);

    /** 申请详情查询接口 —— GET /api/finance/{id} */
    Object getFinance(Long id, Map<String, Object> query);

    /** 申请撤回接口 —— PUT /api/finance/{id}/withdraw */
    Object updateFinanceWithdraw(Long id, Map<String, Object> body);

    /** 驳回 / 撤回后重新提交 —— POST /api/finance/{id}/resubmit */
    Object resubmit(Long id, Map<String, Object> body);
}
