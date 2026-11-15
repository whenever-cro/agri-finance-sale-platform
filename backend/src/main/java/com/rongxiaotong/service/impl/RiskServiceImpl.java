package com.rongxiaotong.service.impl;

import com.rongxiaotong.common.BusinessException;
import com.rongxiaotong.common.ResultCode;
import com.rongxiaotong.mapper.OrderMapper;
import com.rongxiaotong.service.RiskService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

/** Risk服务 默认骨架实现：业务方法标记 TODO，待逐模块补全。 */
@Service
public class RiskServiceImpl implements RiskService {

    @Resource
    private OrderMapper orderMapper;

    @Override
    public Object evaluateCredit(Map<String, Object> query) {
        // TODO 授信评估：基于交易数据计算信用评分与额度
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【授信评估：基于交易数据计算信用评分与额度】待实现");
    }

    @Override
    public Object riskProfile(Map<String, Object> query) {
        // TODO 组织风控展示数据（交易流水、还款能力）
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【组织风控展示数据（交易流水、还款能力）】待实现");
    }
}
