package com.rongxiaotong.service.impl;

import com.rongxiaotong.common.BizUtil;
import com.rongxiaotong.common.BusinessException;
import com.rongxiaotong.common.ResultCode;
import com.rongxiaotong.entity.FinanceApply;
import com.rongxiaotong.entity.LoanOrder;
import com.rongxiaotong.entity.RepaymentPlan;
import com.rongxiaotong.entity.SysUser;
import com.rongxiaotong.mapper.FinanceApplyMapper;
import com.rongxiaotong.mapper.LoanOrderMapper;
import com.rongxiaotong.mapper.RepaymentMapper;
import com.rongxiaotong.mapper.UserMapper;
import com.rongxiaotong.service.LoanService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/** 放款与还款：放款登记（自动生成还款计划）、进度、还款计划与融资订单管理。 */
@Service
public class LoanServiceImpl implements LoanService {

    @Resource
    private LoanOrderMapper loanOrderMapper;
    @Resource
    private RepaymentMapper repaymentMapper;
    @Resource
    private FinanceApplyMapper financeApplyMapper;
    @Resource
    private UserMapper userMapper;
    @Resource
    private FinanceServiceImpl financeService;

    @Override
    public Object disburse(Map<String, Object> body) {
        BizUtil.requireRole(2, 9);
        long investor = BizUtil.requireLogin();
        if (body == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "放款信息不能为空");
        }
        Long applyId = BizUtil.longVal(body, "applyId");
        FinanceApply apply = financeService.requireApply(applyId);
        if (!BizUtil.eq(apply.getStatus(), 3)) {
            throw new BusinessException(ResultCode.CONFLICT, "仅审核通过的申请可放款");
        }
        boolean exists = loanOrderMapper.selectAll().stream()
                .anyMatch(l -> BizUtil.eq(l.getApplyId(), applyId));
        if (exists) {
            throw new BusinessException(ResultCode.CONFLICT, "该申请已登记放款，请勿重复操作");
        }
        BigDecimal loanAmount = BizUtil.decimal(body, "loanAmount");
        if (loanAmount == null) {
            loanAmount = apply.getCreditLimit() != null ? apply.getCreditLimit() : apply.getAmount();
        }
        if (loanAmount == null || loanAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "放款金额必须大于 0");
        }
        BigDecimal rate = BizUtil.decimal(body, "interestRate");
        if (rate == null) {
            rate = new BigDecimal("6.00");
        }
        int term = BizUtil.integer(body, "term", apply.getTerm() == null ? 12 : apply.getTerm());
        if (term <= 0 || term > 120) {
            term = 12;
        }
        LocalDateTime now = LocalDateTime.now();
        LoanOrder loan = new LoanOrder();
        loan.setApplyId(applyId);
        loan.setInvestorId(investor);
        loan.setLoanAmount(loanAmount);
        loan.setInterestRate(rate);
        loan.setTerm(term);
        loan.setDisburseChannel(BizUtil.nvl(BizUtil.str(body, "disburseChannel"), "平台转账"));
        loan.setDisburseTime(now);
        loan.setTrackStatus("已放款");
        loan.setStatus(1);
        loan.setCreateTime(now);
        loanOrderMapper.insert(loan);

        generateRepaymentPlan(loan, rate);

        apply.setStatus(5);
        financeService.save(apply);
        Map<String, Object> out = loanView(loan);
        out.put("repaymentPlans", repaymentViews(loan.getLoanId()));
        out.put("message", "放款登记成功，已生成 " + term + " 期还款计划");
        return out;
    }

    private void generateRepaymentPlan(LoanOrder loan, BigDecimal annualRate) {
        int term = loan.getTerm() == null ? 12 : loan.getTerm();
        BigDecimal principal = BizUtil.nvl(loan.getLoanAmount());
        BigDecimal monthRate = annualRate.divide(BigDecimal.valueOf(1200), 8, RoundingMode.HALF_UP);
        BigDecimal periodPrincipal = principal.divide(BigDecimal.valueOf(term), 2, RoundingMode.HALF_UP);
        for (int i = 1; i <= term; i++) {
            BigDecimal remain = principal.subtract(periodPrincipal.multiply(BigDecimal.valueOf(i - 1)));
            BigDecimal interest = remain.multiply(monthRate).setScale(2, RoundingMode.HALF_UP);
            BigDecimal p = i == term ? principal.subtract(periodPrincipal.multiply(BigDecimal.valueOf(term - 1))) : periodPrincipal;
            RepaymentPlan plan = new RepaymentPlan();
            plan.setLoanId(loan.getLoanId());
            plan.setPeriodNo(i);
            plan.setDueDate(LocalDate.now().plusMonths(i));
            plan.setPrincipal(p);
            plan.setInterest(interest);
            plan.setTotal(p.add(interest));
            plan.setRepayStatus(0);
            repaymentMapper.insert(plan);
        }
    }

    @Override
    public Object getLoanProgress(Long applyid, Map<String, Object> query) {
        FinanceApply apply = financeService.requireApply(applyid);
        requireApplyAccess(apply);
        LoanOrder loan = findByApply(applyid);
        if (loan != null) {
            refreshLoanStatus(loan);
        }
        List<Map<String, Object>> nodes = new ArrayList<>();
        nodes.add(BizUtil.m("step", "提交申请", "done", true, "time", BizUtil.ts(apply.getSubmitTime())));
        nodes.add(BizUtil.m("step", "授信评估", "done", apply.getCreditScore() != null,
                "time", BizUtil.ts(apply.getUpdateTime())));
        nodes.add(BizUtil.m("step", "融资审核", "done", BizUtil.nvl(apply.getStatus(), 0) >= 3,
                "time", BizUtil.ts(apply.getUpdateTime())));
        nodes.add(BizUtil.m("step", "放款", "done", loan != null,
                "time", loan == null ? null : BizUtil.ts(loan.getDisburseTime())));
        return BizUtil.m("applyId", applyid,
                "status", apply.getStatus(),
                "statusText", FinanceServiceImpl.statusText(BizUtil.nvl(apply.getStatus(), 0)),
                "loan", loan == null ? null : loanView(loan),
                "nodes", nodes);
    }

    @Override
    public Object getLoanRepayment(Long applyid, Map<String, Object> query) {
        FinanceApply apply = financeService.requireApply(applyid);
        requireApplyAccess(apply);
        LoanOrder loan = findByApply(applyid);
        if (loan == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "该申请尚无放款记录");
        }
        refreshLoanStatus(loan);
        List<Map<String, Object>> plans = repaymentViews(loan.getLoanId());
        BigDecimal total = BigDecimal.ZERO;
        BigDecimal paid = BigDecimal.ZERO;
        for (RepaymentPlan p : plansOf(loan.getLoanId())) {
            total = total.add(BizUtil.nvl(p.getTotal()));
            if (BizUtil.eq(p.getRepayStatus(), 1)) {
                paid = paid.add(BizUtil.nvl(p.getTotal()));
            }
        }
        return BizUtil.m("loanId", loan.getLoanId(), "applyId", applyid,
                "loanAmount", loan.getLoanAmount(), "term", loan.getTerm(),
                "loanStatus", loan.getStatus(), "loanStatusText", loanStatusText(BizUtil.nvl(loan.getStatus(), 1)),
                "totalRepayment", total, "paidAmount", paid,
                "remainingAmount", total.subtract(paid), "plans", plans);
    }

    @Override
    public Object repay(Long applyid, Map<String, Object> body) {
        long uid = BizUtil.requireLogin();
        FinanceApply apply = financeService.requireApply(applyid);
        if (!BizUtil.isAdmin() && !BizUtil.eq(apply.getFarmerId(), uid)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "仅借款农户本人或管理员可登记还款");
        }
        LoanOrder loan = findByApply(applyid);
        if (loan == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "该申请尚无放款记录");
        }
        if (BizUtil.eq(loan.getStatus(), 3)) {
            throw new BusinessException(ResultCode.CONFLICT, "该笔贷款已结清");
        }
        Long planId = body == null ? null : BizUtil.longVal(body, "planId");
        if (planId == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "请选择要偿还的期次");
        }
        RepaymentPlan plan = repaymentMapper.selectById(planId);
        if (plan == null || !BizUtil.eq(plan.getLoanId(), loan.getLoanId())) {
            throw new BusinessException(ResultCode.NOT_FOUND, "还款计划不存在");
        }
        if (BizUtil.eq(plan.getRepayStatus(), 1)) {
            throw new BusinessException(ResultCode.CONFLICT, "该期已还清，请勿重复还款");
        }
        for (RepaymentPlan p : plansOf(loan.getLoanId())) {
            if (BizUtil.nvl(p.getPeriodNo(), 0) < BizUtil.nvl(plan.getPeriodNo(), 0)
                    && !BizUtil.eq(p.getRepayStatus(), 1)) {
                throw new BusinessException(ResultCode.CONFLICT, "请先偿还第 " + p.getPeriodNo() + " 期");
            }
        }
        plan.setRepayStatus(1);
        plan.setRepayTime(LocalDateTime.now());
        repaymentMapper.updateById(plan);

        boolean allPaid = true;
        for (RepaymentPlan p : plansOf(loan.getLoanId())) {
            if (!BizUtil.eq(p.getRepayStatus(), 1)) {
                allPaid = false;
                break;
            }
        }
        if (allPaid) {
            loan.setStatus(3);
            loan.setTrackStatus("已结清");
            loanOrderMapper.updateById(loan);
            apply.setStatus(7);
            financeService.save(apply);
        } else {
            refreshLoanStatus(loan);
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> out = (Map<String, Object>) getLoanRepayment(applyid, null);
        out.put("repaidPlanId", planId);
        out.put("message", allPaid ? "还款成功，贷款已结清" : "第 " + plan.getPeriodNo() + " 期还款成功");
        return out;
    }

    /**
     * 按期次刷新贷款状态：逾期未还的计划标记为逾期（repay_status=2），
     * 并把 loan_order.status 推进到 1 已放款 / 2 还款中 / 3 已结清 / 4 逾期。
     */
    private void refreshLoanStatus(LoanOrder loan) {
        List<RepaymentPlan> plans = plansOf(loan.getLoanId());
        if (plans.isEmpty()) {
            return;
        }
        LocalDate today = LocalDate.now();
        boolean hasOverdue = false;
        int paidCount = 0;
        for (RepaymentPlan p : plans) {
            if (BizUtil.eq(p.getRepayStatus(), 1)) {
                paidCount++;
                continue;
            }
            boolean overdue = BizUtil.eq(p.getRepayStatus(), 2)
                    || (p.getDueDate() != null && p.getDueDate().isBefore(today));
            if (overdue) {
                hasOverdue = true;
                if (!BizUtil.eq(p.getRepayStatus(), 2)) {
                    p.setRepayStatus(2);
                    repaymentMapper.updateById(p);
                }
            }
        }
        int expect;
        if (paidCount == plans.size()) {
            expect = 3;
        } else if (hasOverdue) {
            expect = 4;
        } else if (paidCount > 0) {
            expect = 2;
        } else {
            expect = 1;
        }
        if (!BizUtil.eq(loan.getStatus(), expect)) {
            loan.setStatus(expect);
            loan.setTrackStatus(loanStatusText(expect));
            loanOrderMapper.updateById(loan);
        }
    }

    /** 放款/还款信息可见范围：借款农户本人、放款投资方、投资方角色与管理员。 */
    private void requireApplyAccess(FinanceApply apply) {
        long uid = BizUtil.requireLogin();
        Integer role = BizUtil.role();
        if (BizUtil.isAdmin() || BizUtil.eq(apply.getFarmerId(), uid)
                || (role != null && role == 2)) {
            return;
        }
        LoanOrder loan = findByApply(apply.getApplyId());
        if (loan != null && BizUtil.eq(loan.getInvestorId(), uid)) {
            return;
        }
        throw new BusinessException(ResultCode.FORBIDDEN, "无权查看该申请的放款信息");
    }

    private static String loanStatusText(int status) {
        switch (status) {
            case 0:
                return "待放款";
            case 1:
                return "已放款";
            case 2:
                return "还款中";
            case 3:
                return "已结清";
            case 4:
                return "逾期";
            default:
                return "未知状态";
        }
    }

    private List<RepaymentPlan> plansOf(Long loanId) {
        List<RepaymentPlan> plans = BizUtil.filter(repaymentMapper.selectAll(),
                p -> BizUtil.eq(p.getLoanId(), loanId));
        plans.sort(Comparator.comparing(RepaymentPlan::getPeriodNo,
                Comparator.nullsLast(Comparator.naturalOrder())));
        return plans;
    }

    @Override
    public Object listAdminList(Map<String, Object> query) {
        BizUtil.requireRole(2, 9);
        Integer status = BizUtil.integer(query, "status");
        List<LoanOrder> all = BizUtil.filter(loanOrderMapper.selectAll(),
                l -> status == null || BizUtil.eq(l.getStatus(), status));
        all.sort(Comparator.comparing(LoanOrder::getCreateTime,
                Comparator.nullsLast(Comparator.reverseOrder())));
        return BizUtil.page(all, query, l -> {
            Map<String, Object> m = loanView(l);
            FinanceApply a = l.getApplyId() == null ? null : financeApplyMapper.selectById(l.getApplyId());
            m.put("purpose", a == null ? null : a.getPurpose());
            m.put("farmerName", farmerName(a));
            return m;
        });
    }

    @Override
    public Object listPending(Map<String, Object> query) {
        BizUtil.requireRole(2, 9);
        List<FinanceApply> pending = BizUtil.filter(financeApplyMapper.selectAll(),
                a -> BizUtil.eq(a.getStatus(), 3));
        pending.sort(Comparator.comparing(FinanceApply::getSubmitTime,
                Comparator.nullsLast(Comparator.reverseOrder())));
        return BizUtil.page(pending, query, a -> {
            Map<String, Object> m = financeService.view(a, true);
            m.put("suggestAmount", a.getCreditLimit() == null ? a.getAmount() : a.getCreditLimit());
            return m;
        });
    }

    private LoanOrder findByApply(Long applyId) {
        if (applyId == null) {
            return null;
        }
        return loanOrderMapper.selectAll().stream()
                .filter(l -> BizUtil.eq(l.getApplyId(), applyId)).findFirst().orElse(null);
    }

    private String farmerName(FinanceApply a) {
        if (a == null || a.getFarmerId() == null) {
            return "平台用户";
        }
        SysUser u = userMapper.selectById(a.getFarmerId());
        return u == null ? "平台用户" : BizUtil.nvl(u.getRealName(), u.getUsername());
    }

    private List<Map<String, Object>> repaymentViews(Long loanId) {
        List<RepaymentPlan> plans = BizUtil.filter(repaymentMapper.selectAll(),
                p -> BizUtil.eq(p.getLoanId(), loanId));
        plans.sort(Comparator.comparing(RepaymentPlan::getPeriodNo,
                Comparator.nullsLast(Comparator.naturalOrder())));
        List<Map<String, Object>> rows = new ArrayList<>();
        for (RepaymentPlan p : plans) {
            rows.add(planView(p));
        }
        return rows;
    }

    private Map<String, Object> planView(RepaymentPlan p) {
        return BizUtil.m("planId", p.getPlanId(), "loanId", p.getLoanId(),
                "periodNo", p.getPeriodNo(), "dueDate", BizUtil.ds(p.getDueDate()),
                "principal", p.getPrincipal(), "interest", p.getInterest(), "total", p.getTotal(),
                "repayStatus", p.getRepayStatus(),
                "repayStatusText", BizUtil.eq(p.getRepayStatus(), 1) ? "已还" :
                        BizUtil.eq(p.getRepayStatus(), 2) ? "逾期" : "未还",
                "repayTime", BizUtil.ts(p.getRepayTime()));
    }

    private Map<String, Object> loanView(LoanOrder l) {
        SysUser u = userMapper.selectById(l.getInvestorId());
        return BizUtil.m("loanId", l.getLoanId(), "applyId", l.getApplyId(),
                "investorId", l.getInvestorId(),
                "investorName", u == null ? "平台投资方" : BizUtil.nvl(u.getRealName(), u.getUsername()),
                "loanAmount", l.getLoanAmount(), "interestRate", l.getInterestRate(),
                "term", l.getTerm(), "disburseChannel", l.getDisburseChannel(),
                "disburseTime", BizUtil.ts(l.getDisburseTime()),
                "trackStatus", l.getTrackStatus(), "status", l.getStatus(),
                "createTime", BizUtil.ts(l.getCreateTime()));
    }
}
