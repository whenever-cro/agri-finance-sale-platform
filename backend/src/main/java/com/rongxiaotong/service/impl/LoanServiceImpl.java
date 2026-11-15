package com.rongxiaotong.service.impl;

import com.rongxiaotong.common.BusinessException;
import com.rongxiaotong.common.ResultCode;
import com.rongxiaotong.mapper.LoanOrderMapper;
import com.rongxiaotong.service.LoanService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

/** Loan服务 默认骨架实现：业务方法标记 TODO，待逐模块补全。 */
@Service
public class LoanServiceImpl implements LoanService {

    @Resource
    private LoanOrderMapper loanOrderMapper;

    @Override
    public Object disburse(Map<String, Object> body) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 LoanOrderMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【放款登记接口】待实现");
    }

    @Override
    public Object getLoanProgress(Long applyid, Map<String, Object> query) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 LoanOrderMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【放款进度查询接口】待实现");
    }

    @Override
    public Object getLoanRepayment(Long applyid, Map<String, Object> query) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 LoanOrderMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【还款计划查询接口】待实现");
    }

    @Override
    public Object listAdminList(Map<String, Object> query) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 LoanOrderMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【融资订单管理接口】待实现");
    }
}
