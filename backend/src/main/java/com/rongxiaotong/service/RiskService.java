package com.rongxiaotong.service;

import java.util.Map;

/** Risk服务 —— 业务逻辑层，方法由《概要设计说明书》3.3 接口清单生成。 */
public interface RiskService {

    /** 授信评估：基于交易数据计算信用评分与额度 */
    Object evaluateCredit(Map<String, Object> query);

    /** 组织风控展示数据（交易流水、还款能力） */
    Object riskProfile(Map<String, Object> query);
}
