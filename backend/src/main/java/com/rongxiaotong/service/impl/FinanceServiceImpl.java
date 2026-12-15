package com.rongxiaotong.service.impl;

import com.rongxiaotong.common.BizUtil;
import com.rongxiaotong.common.BusinessException;
import com.rongxiaotong.common.PageResult;
import com.rongxiaotong.common.QueryUtil;
import com.rongxiaotong.common.ResultCode;
import com.rongxiaotong.dto.FinanceApplyDTO;
import com.rongxiaotong.entity.AuditRecord;
import com.rongxiaotong.entity.FinanceApply;
import com.rongxiaotong.entity.FinanceMaterial;
import com.rongxiaotong.entity.SysUser;
import com.rongxiaotong.mapper.AuditRecordMapper;
import com.rongxiaotong.mapper.FinanceApplyMapper;
import com.rongxiaotong.mapper.FinanceMaterialMapper;
import com.rongxiaotong.mapper.UserMapper;
import com.rongxiaotong.service.FinanceService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/** 融资服务：申请提交、资料上传、记录查询、详情与撤回。 */
@Service
public class FinanceServiceImpl implements FinanceService {

    private static final String[] STATUS_TEXT = {
            "待评估", "待匹配", "待审核", "已通过", "已驳回", "已放款", "已撤回", "已结清"
    };

    @Resource
    private FinanceApplyMapper financeApplyMapper;
    @Resource
    private FinanceMaterialMapper financeMaterialMapper;
    @Resource
    private AuditRecordMapper auditRecordMapper;
    @Resource
    private UserMapper userMapper;

    @Override
    public Object apply(FinanceApplyDTO body) {
        long uid = BizUtil.requireLogin();
        if (body == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "融资申请内容不能为空");
        }
        BigDecimal amount = body.getAmount();
        String purpose = QueryUtil.trim(body.getPurpose());
        Integer term = body.getTerm();
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "申请金额必须大于 0");
        }
        if (purpose == null || purpose.isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "融资用途不能为空");
        }
        if (term == null || term <= 0 || term > 120) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "融资期限需为 1~120 个月");
        }
        LocalDateTime now = LocalDateTime.now();
        FinanceApply apply = new FinanceApply();
        apply.setFarmerId(uid);
        apply.setAmount(amount);
        apply.setPurpose(purpose);
        apply.setTerm(term);
        apply.setRepaySource(QueryUtil.trim(body.getRepaySource()));
        apply.setStatus(0);
        apply.setSubmitTime(now);
        apply.setUpdateTime(now);
        financeApplyMapper.insert(apply);
        return view(apply, false);
    }

    @Override
    public Object createMaterials(Long id, Map<String, Object> body) {
        long uid = BizUtil.requireLogin();
        FinanceApply apply = requireOwned(id, uid);
        if (body == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "资料内容不能为空");
        }
        List<Map<String, Object>> items = new ArrayList<>();
        Object rawList = body.get("materials");
        if (rawList instanceof List) {
            for (Object o : (List<?>) rawList) {
                if (o instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> item = (Map<String, Object>) o;
                    items.add(item);
                }
            }
        } else {
            items.add(body);
        }
        if (items.isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "请至少上传一份资料");
        }
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Map<String, Object> item : items) {
            String fileUrl = BizUtil.str(item, "fileUrl");
            if (fileUrl == null) {
                fileUrl = BizUtil.str(item, "url");
            }
            String fileName = BizUtil.nvl(BizUtil.str(item, "fileName"), "申请资料");
            Integer type = BizUtil.integer(item, "type", 5);
            if (fileUrl == null) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "资料 fileUrl 不能为空");
            }
            FinanceMaterial material = new FinanceMaterial();
            material.setApplyId(apply.getApplyId());
            material.setType(type == null || type < 1 || type > 5 ? 5 : type);
            material.setFileName(fileName);
            material.setFileUrl(fileUrl);
            material.setUploadTime(LocalDateTime.now());
            financeMaterialMapper.insert(material);
            rows.add(materialView(material));
        }
        return rows;
    }

    @Override
    public Object listFinanceList(Map<String, Object> query) {
        long uid = BizUtil.requireLogin();
        Integer status = BizUtil.integer(query, "status");
        String keyword = BizUtil.str(query, "keyword");
        List<FinanceApply> all = BizUtil.filter(financeApplyMapper.selectAll(), a ->
                (BizUtil.isAdmin() || BizUtil.eq(a.getFarmerId(), uid))
                        && (status == null || BizUtil.eq(a.getStatus(), status))
                        && (keyword == null || (a.getPurpose() != null && a.getPurpose().contains(keyword))));
        all.sort(Comparator.comparing(FinanceApply::getSubmitTime,
                Comparator.nullsLast(Comparator.reverseOrder())));
        return BizUtil.page(all, query, a -> view(a, false));
    }

    @Override
    public Object getFinance(Long id, Map<String, Object> query) {
        long uid = BizUtil.requireLogin();
        FinanceApply apply = requireOwned(id, uid);
        Map<String, Object> out = view(apply, true);
        List<Map<String, Object>> materials = new ArrayList<>();
        for (FinanceMaterial m : BizUtil.filter(financeMaterialMapper.selectAll(),
                m -> BizUtil.eq(m.getApplyId(), id))) {
            materials.add(materialView(m));
        }
        out.put("materials", materials);
        List<Map<String, Object>> audits = new ArrayList<>();
        for (AuditRecord r : BizUtil.filter(auditRecordMapper.selectAll(),
                r -> BizUtil.eq(r.getApplyId(), id))) {
            audits.add(BizUtil.m("auditId", r.getAuditId(), "result", r.getResult(),
                    "opinion", r.getOpinion(), "auditTime", BizUtil.ts(r.getAuditTime())));
        }
        out.put("auditRecords", audits);
        return out;
    }

    @Override
    public Object updateFinanceWithdraw(Long id, Map<String, Object> body) {
        long uid = BizUtil.requireLogin();
        FinanceApply apply = requireOwned(id, uid);
        int status = BizUtil.nvl(apply.getStatus(), 0);
        if (status >= 3) {
            throw new BusinessException(ResultCode.CONFLICT, "当前状态的申请不可撤回");
        }
        apply.setStatus(6);
        apply.setUpdateTime(LocalDateTime.now());
        financeApplyMapper.updateById(apply);
        return view(apply, false);
    }

    @Override
    public Object resubmit(Long id, Map<String, Object> body) {
        long uid = BizUtil.requireLogin();
        FinanceApply apply = requireOwned(id, uid);
        int status = BizUtil.nvl(apply.getStatus(), 0);
        if (status != 4 && status != 6) {
            throw new BusinessException(ResultCode.CONFLICT, "仅已驳回或已撤回的申请可重新提交");
        }
        if (body != null) {
            java.math.BigDecimal amount = BizUtil.decimal(body, "amount");
            if (amount != null) {
                if (amount.compareTo(java.math.BigDecimal.ZERO) <= 0) {
                    throw new BusinessException(ResultCode.BAD_REQUEST, "申请金额必须大于 0");
                }
                apply.setAmount(amount);
            }
            String purpose = BizUtil.str(body, "purpose");
            if (purpose != null) {
                apply.setPurpose(purpose);
            }
            Integer term = BizUtil.integer(body, "term");
            if (term != null && term > 0) {
                apply.setTerm(term);
            }
            String repaySource = BizUtil.str(body, "repaySource");
            if (repaySource != null) {
                apply.setRepaySource(repaySource);
            }
        }
        apply.setStatus(0);
        apply.setSubmitTime(LocalDateTime.now());
        apply.setUpdateTime(LocalDateTime.now());
        financeApplyMapper.updateById(apply);
        Map<String, Object> out = view(apply, false);
        out.put("message", "申请已重新提交，等待重新评估");
        return out;
    }

    private FinanceApply requireOwned(Long id, long uid) {
        FinanceApply apply = id == null ? null : financeApplyMapper.selectById(id);
        if (apply == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "融资申请不存在");
        }
        if (!BizUtil.isAdmin() && !BizUtil.eq(apply.getFarmerId(), uid)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只能查看自己的融资申请");
        }
        return apply;
    }

    private Map<String, Object> materialView(FinanceMaterial m) {
        return BizUtil.m("materialId", m.getMaterialId(), "applyId", m.getApplyId(),
                "type", m.getType(), "fileName", m.getFileName(), "fileUrl", m.getFileUrl(),
                "uploadTime", BizUtil.ts(m.getUploadTime()));
    }

    /** 对外视图；withExtra=true 时附带申请人姓名。 */
    public Map<String, Object> view(FinanceApply a, boolean withExtra) {
        int status = BizUtil.nvl(a.getStatus(), 0);
        Map<String, Object> out = BizUtil.m(
                "applyId", a.getApplyId(), "farmerId", a.getFarmerId(),
                "amount", a.getAmount(), "purpose", a.getPurpose(), "term", a.getTerm(),
                "repaySource", a.getRepaySource(), "groupId", a.getGroupId(),
                "creditScore", a.getCreditScore(), "creditLimit", a.getCreditLimit(),
                "status", status, "statusText", statusText(status),
                "submitTime", BizUtil.ts(a.getSubmitTime()),
                "updateTime", BizUtil.ts(a.getUpdateTime()));
        if (withExtra) {
            SysUser u = a.getFarmerId() == null ? null : userMapper.selectById(a.getFarmerId());
            out.put("farmerName", u == null ? "平台用户" : BizUtil.nvl(u.getRealName(), u.getUsername()));
            out.put("region", u == null ? null : u.getRegion());
        }
        return out;
    }

    public static String statusText(int status) {
        return status >= 0 && status < STATUS_TEXT.length ? STATUS_TEXT[status] : "未知状态";
    }

    /** 供风控/匹配/审核模块复用：按申请 ID 取实体。 */
    public FinanceApply requireApply(Long id) {
        FinanceApply a = id == null ? null : financeApplyMapper.selectById(id);
        if (a == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "融资申请不存在");
        }
        return a;
    }

    /** 供审核/放款模块复用：保存申请状态。 */
    public void save(FinanceApply a) {
        a.setUpdateTime(LocalDateTime.now());
        financeApplyMapper.updateById(a);
    }

    /** 供统计模块复用。 */
    public PageResult<Map<String, Object>> pageAll(Map<String, Object> query) {
        return BizUtil.page(financeApplyMapper.selectAll(), query, a -> view(a, true));
    }
}
