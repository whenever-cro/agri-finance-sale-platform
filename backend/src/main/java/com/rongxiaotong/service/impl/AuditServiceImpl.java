package com.rongxiaotong.service.impl;

import com.rongxiaotong.common.BusinessException;
import com.rongxiaotong.common.ResultCode;
import com.rongxiaotong.mapper.AuditRecordMapper;
import com.rongxiaotong.service.AuditService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;
import com.rongxiaotong.dto.AuditDecisionDTO;

/** Audit服务 默认骨架实现：业务方法标记 TODO，待逐模块补全。 */
@Service
public class AuditServiceImpl implements AuditService {

    @Resource
    private AuditRecordMapper auditRecordMapper;

    @Override
    public Object listAuditPending(Map<String, Object> query) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 AuditRecordMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【待审列表接口】待实现");
    }

    @Override
    public Object getAudit(Long applyid, Map<String, Object> query) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 AuditRecordMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【审核详情接口】待实现");
    }

    @Override
    public Object getAuditRisk(Long applyid, Map<String, Object> query) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 AuditRecordMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【风控信息接口】待实现");
    }

    @Override
    public Object decision(Long applyid, AuditDecisionDTO body) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 AuditRecordMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【审核决策提交接口】待实现");
    }

    @Override
    public Object listAuditRecords(Map<String, Object> query) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 AuditRecordMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【审核记录查询接口】待实现");
    }
}
