package com.rongxiaotong.service.impl;

import com.rongxiaotong.common.BusinessException;
import com.rongxiaotong.common.ResultCode;
import com.rongxiaotong.mapper.FinanceApplyMapper;
import com.rongxiaotong.service.FinanceService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;
import com.rongxiaotong.dto.FinanceApplyDTO;

/** Finance服务 默认骨架实现：业务方法标记 TODO，待逐模块补全。 */
@Service
public class FinanceServiceImpl implements FinanceService {

    @Resource
    private FinanceApplyMapper financeApplyMapper;

    @Override
    public Object apply(FinanceApplyDTO body) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 FinanceApplyMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【融资申请提交接口】待实现");
    }

    @Override
    public Object createMaterials(Long id, Map<String, Object> body) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 FinanceApplyMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【申请资料上传接口】待实现");
    }

    @Override
    public Object listFinanceList(Map<String, Object> query) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 FinanceApplyMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【申请记录查询接口】待实现");
    }

    @Override
    public Object getFinance(Long id, Map<String, Object> query) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 FinanceApplyMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【申请详情查询接口】待实现");
    }

    @Override
    public Object updateFinanceWithdraw(Long id, Map<String, Object> body) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 FinanceApplyMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【申请撤回接口】待实现");
    }
}
