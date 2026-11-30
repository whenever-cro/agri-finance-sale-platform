package com.rongxiaotong.service.impl;

import com.rongxiaotong.common.BizUtil;
import com.rongxiaotong.common.BusinessException;
import com.rongxiaotong.common.ResultCode;
import com.rongxiaotong.dto.AuditDecisionDTO;
import com.rongxiaotong.entity.AuditRecord;
import com.rongxiaotong.entity.FinanceApply;
import com.rongxiaotong.entity.FinanceMaterial;
import com.rongxiaotong.entity.SysUser;
import com.rongxiaotong.mapper.AuditRecordMapper;
import com.rongxiaotong.mapper.FinanceApplyMapper;
import com.rongxiaotong.mapper.FinanceMaterialMapper;
import com.rongxiaotong.mapper.UserMapper;
import com.rongxiaotong.service.AuditService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/** 融资审核：待审列表、审核详情、风控快照、决策提交与审核记录。 */
@Service
public class AuditServiceImpl implements AuditService {

    @Resource
    private AuditRecordMapper auditRecordMapper;
    @Resource
    private FinanceApplyMapper financeApplyMapper;
    @Resource
    private FinanceMaterialMapper financeMaterialMapper;
    @Resource
    private UserMapper userMapper;
    @Resource
    private FinanceServiceImpl financeService;
    @Resource
    private RiskServiceImpl riskService;

    @Override
    public Object listAuditPending(Map<String, Object> query) {
        BizUtil.requireRole(2, 9);
        List<FinanceApply> pending = BizUtil.filter(financeApplyMapper.selectAll(), a ->
                BizUtil.eq(a.getStatus(), 2) || BizUtil.eq(a.getStatus(), 1));
        pending.sort(Comparator.comparing(FinanceApply::getSubmitTime,
                Comparator.nullsLast(Comparator.reverseOrder())));
        return BizUtil.page(pending, query, a -> financeService.view(a, true));
    }

    @Override
    public Object getAudit(Long applyid, Map<String, Object> query) {
        BizUtil.requireRole(2, 9);
        FinanceApply apply = financeService.requireApply(applyid);
        Map<String, Object> out = financeService.view(apply, true);
        List<Map<String, Object>> materials = new ArrayList<>();
        for (FinanceMaterial m : BizUtil.filter(financeMaterialMapper.selectAll(),
                x -> BizUtil.eq(x.getApplyId(), applyid))) {
            materials.add(BizUtil.m("materialId", m.getMaterialId(), "type", m.getType(),
                    "fileName", m.getFileName(), "fileUrl", m.getFileUrl(),
                    "uploadTime", BizUtil.ts(m.getUploadTime())));
        }
        out.put("materials", materials);
        out.put("risk", riskService.creditOf(apply.getFarmerId(), apply.getAmount()));
        return out;
    }

    @Override
    public Object getAuditRisk(Long applyid, Map<String, Object> query) {
        BizUtil.requireRole(2, 9);
        FinanceApply apply = financeService.requireApply(applyid);
        Map<String, Object> q = BizUtil.m("farmerId", apply.getFarmerId());
        Object profile = riskService.riskProfile(q);
        Map<String, Object> out = BizUtil.m("applyId", applyid);
        if (profile instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> p = (Map<String, Object>) profile;
            out.putAll(p);
        }
        return out;
    }

    @Override
    public Object decision(Long applyid, AuditDecisionDTO body) {
        BizUtil.requireRole(2, 9);
        long auditor = BizUtil.requireLogin();
        FinanceApply apply = financeService.requireApply(applyid);
        if (body == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "审核决策不能为空");
        }
        String raw = body.getDecision();
        String decision = raw == null ? "" : raw.trim().toLowerCase();
        String opinion = body.getOpinion();
        int status = BizUtil.nvl(apply.getStatus(), 0);
        if (status != 1 && status != 2) {
            throw new BusinessException(ResultCode.CONFLICT, "该申请当前状态不可审核");
        }
        int result;
        int nextStatus;
        if ("pass".equals(decision) || "approve".equals(decision) || "通过".equals(decision) || "1".equals(decision)) {
            result = 1;
            nextStatus = 3;
        } else if ("reject".equals(decision) || "驳回".equals(decision) || "2".equals(decision)) {
            result = 2;
            nextStatus = 4;
        } else if ("supplement".equals(decision) || "补材料".equals(decision) || "3".equals(decision)) {
            result = 3;
            nextStatus = 2;
        } else {
            throw new BusinessException(ResultCode.BAD_REQUEST, "decision 仅支持 pass / reject / supplement");
        }
        if (body.getCreditLimit() != null && result == 1) {
            apply.setCreditLimit(body.getCreditLimit());
        }
        apply.setStatus(nextStatus);
        financeService.save(apply);

        AuditRecord record = new AuditRecord();
        record.setApplyId(applyid);
        record.setAuditorId(auditor);
        record.setResult(result);
        record.setOpinion(opinion);
        Map<String, Object> risk = riskService.creditOf(apply.getFarmerId(), apply.getAmount());
        record.setRiskSnapshot(risk.toString());
        record.setAuditTime(LocalDateTime.now());
        auditRecordMapper.insert(record);

        Map<String, Object> out = financeService.view(apply, true);
        out.put("auditResult", result);
        out.put("opinion", opinion);
        out.put("message", result == 1 ? "审核通过，等待放款" : result == 2 ? "申请已驳回" : "已退回补充材料");
        return out;
    }

    @Override
    public Object listAuditRecords(Map<String, Object> query) {
        BizUtil.requireRole(2, 9);
        long uid = BizUtil.requireLogin();
        Long applyId = BizUtil.longVal(query, "applyId");
        List<AuditRecord> all = BizUtil.filter(auditRecordMapper.selectAll(), r ->
                (BizUtil.isAdmin() || BizUtil.eq(r.getAuditorId(), uid))
                        && (applyId == null || BizUtil.eq(r.getApplyId(), applyId)));
        all.sort(Comparator.comparing(AuditRecord::getAuditTime,
                Comparator.nullsLast(Comparator.reverseOrder())));
        return BizUtil.page(all, query, r -> {
            SysUser u = userMapper.selectById(r.getAuditorId());
            return BizUtil.m("auditId", r.getAuditId(), "applyId", r.getApplyId(),
                    "auditorId", r.getAuditorId(),
                    "auditorName", u == null ? "平台用户" : BizUtil.nvl(u.getRealName(), u.getUsername()),
                    "result", r.getResult(),
                    "resultText", r.getResult() == null ? "" :
                            r.getResult() == 1 ? "通过" : r.getResult() == 2 ? "驳回" : "补材料",
                    "opinion", r.getOpinion(), "riskSnapshot", r.getRiskSnapshot(),
                    "auditTime", BizUtil.ts(r.getAuditTime()));
        });
    }
}
