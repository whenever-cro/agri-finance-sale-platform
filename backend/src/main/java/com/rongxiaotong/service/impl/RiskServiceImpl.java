package com.rongxiaotong.service.impl;

import com.rongxiaotong.common.BizUtil;
import com.rongxiaotong.common.BusinessException;
import com.rongxiaotong.common.ResultCode;
import com.rongxiaotong.entity.FinanceApply;
import com.rongxiaotong.entity.LoanOrder;
import com.rongxiaotong.entity.RepaymentPlan;
import com.rongxiaotong.entity.ShopOrder;
import com.rongxiaotong.entity.SysUser;
import com.rongxiaotong.mapper.FinanceApplyMapper;
import com.rongxiaotong.mapper.LoanOrderMapper;
import com.rongxiaotong.mapper.OrderMapper;
import com.rongxiaotong.mapper.RepaymentMapper;
import com.rongxiaotong.mapper.UserMapper;
import com.rongxiaotong.service.RiskService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 风控服务：基于平台交易与融资数据计算信用评分、授信额度与风控画像。 */
@Service
public class RiskServiceImpl implements RiskService {

    @Resource
    private UserMapper userMapper;
    @Resource
    private FinanceApplyMapper financeApplyMapper;
    @Resource
    private OrderMapper orderMapper;
    @Resource
    private LoanOrderMapper loanOrderMapper;
    @Resource
    private RepaymentMapper repaymentMapper;

    @Override
    public Object evaluateCredit(Map<String, Object> query) {
        Long farmerId = BizUtil.longVal(query, "farmerId");
        if (farmerId == null) {
            farmerId = BizUtil.requireLogin();
        }
        BigDecimal amount = BizUtil.decimal(query, "amount");
        return creditOf(farmerId, amount);
    }

    @Override
    public Object riskProfile(Map<String, Object> query) {
        Long farmerId = BizUtil.longVal(query, "farmerId");
        if (farmerId == null) {
            farmerId = BizUtil.requireLogin();
        }
        SysUser user = userMapper.selectById(farmerId);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }
        final Long targetId = farmerId;
        List<ShopOrder> sales = BizUtil.filter(orderMapper.selectAll(),
                o -> BizUtil.eq(o.getSellerId(), targetId) && BizUtil.eq(o.getStatus(), 4));
        List<FinanceApply> applies = BizUtil.filter(financeApplyMapper.selectAll(),
                a -> BizUtil.eq(a.getFarmerId(), targetId));
        List<LoanOrder> loans = BizUtil.filter(loanOrderMapper.selectAll(),
                l -> applies.stream().anyMatch(a -> BizUtil.eq(a.getApplyId(), l.getApplyId())));
        BigDecimal salesAmount = BigDecimal.ZERO;
        for (ShopOrder o : sales) {
            salesAmount = salesAmount.add(BizUtil.nvl(o.getPayAmount() == null ? o.getTotalAmount() : o.getPayAmount()));
        }
        BigDecimal loanAmount = BigDecimal.ZERO;
        for (LoanOrder l : loans) {
            loanAmount = loanAmount.add(BizUtil.nvl(l.getLoanAmount()));
        }
        int overdue = 0;
        for (RepaymentPlan p : repaymentMapper.selectAll()) {
            if (loans.stream().anyMatch(l -> BizUtil.eq(l.getLoanId(), p.getLoanId()))
                    && BizUtil.eq(p.getRepayStatus(), 2)) {
                overdue++;
            }
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("userId", farmerId);
        out.put("realName", BizUtil.nvl(user.getRealName(), user.getUsername()));
        out.put("region", user.getRegion());
        out.put("verifyStatus", user.getVerifyStatus());
        out.put("scaleLevel", user.getScaleLevel());
        out.put("completedOrderCount", sales.size());
        out.put("totalSalesAmount", salesAmount);
        out.put("financeApplyCount", applies.size());
        out.put("totalLoanAmount", loanAmount);
        out.put("overduePeriods", overdue);
        out.put("credit", creditOf(farmerId, null));
        List<Map<String, Object>> flows = new ArrayList<>();
        for (ShopOrder o : sales) {
            flows.add(BizUtil.m("type", "销售订单", "orderNo", o.getOrderNo(),
                    "amount", o.getPayAmount() == null ? o.getTotalAmount() : o.getPayAmount(),
                    "time", BizUtil.ts(o.getFinishTime())));
        }
        out.put("tradeFlows", flows);
        return out;
    }

    /**
     * 信用评分模型（课程项目简化版）：基础分 + 实名 + 经营规模 + 历史履约 + 交易活跃度 - 逾期。
     * 授信额度 = 评分系数 × 申请金额（未传申请金额时按评分 × 1000 估算）。
     */
    public Map<String, Object> creditOf(Long farmerId, BigDecimal applyAmount) {
        SysUser user = userMapper.selectById(farmerId);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }
        int score = 60;
        List<String> factors = new ArrayList<>();
        factors.add("基础信用分 60");
        if (BizUtil.eq(user.getVerifyStatus(), 2)) {
            score += 10;
            factors.add("已实名认证 +10");
        }
        int scale = BizUtil.nvl(user.getScaleLevel(), 1);
        score += scale * 5;
        factors.add("经营规模等级 " + scale + " → +" + (scale * 5));

        List<FinanceApply> applies = BizUtil.filter(financeApplyMapper.selectAll(),
                a -> BizUtil.eq(a.getFarmerId(), farmerId));
        long settled = applies.stream().filter(a -> BizUtil.eq(a.getStatus(), 7)).count();
        int settledBonus = (int) Math.min(settled * 5, 15);
        score += settledBonus;
        factors.add("历史结清融资 " + settled + " 笔 → +" + settledBonus);

        List<ShopOrder> sales = BizUtil.filter(orderMapper.selectAll(),
                o -> BizUtil.eq(o.getSellerId(), farmerId) && BizUtil.eq(o.getStatus(), 4));
        int orderBonus = Math.min(sales.size() * 2, 10);
        score += orderBonus;
        factors.add("已完成销售订单 " + sales.size() + " 笔 → +" + orderBonus);

        List<LoanOrder> loans = BizUtil.filter(loanOrderMapper.selectAll(),
                l -> applies.stream().anyMatch(a -> BizUtil.eq(a.getApplyId(), l.getApplyId())));
        int overdue = 0;
        for (RepaymentPlan p : repaymentMapper.selectAll()) {
            if (loans.stream().anyMatch(l -> BizUtil.eq(l.getLoanId(), p.getLoanId()))
                    && BizUtil.eq(p.getRepayStatus(), 2)) {
                overdue++;
            }
        }
        int overduePenalty = Math.min(overdue * 5, 20);
        score -= overduePenalty;
        if (overdue > 0) {
            factors.add("历史逾期 " + overdue + " 期 → -" + overduePenalty);
        }
        score = Math.max(0, Math.min(100, score));

        BigDecimal limit;
        if (applyAmount != null && applyAmount.compareTo(BigDecimal.ZERO) > 0) {
            limit = applyAmount.multiply(BigDecimal.valueOf(score))
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("1.20")).setScale(2, RoundingMode.HALF_UP);
        } else {
            limit = BigDecimal.valueOf(score).multiply(BigDecimal.valueOf(1000));
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("farmerId", farmerId);
        out.put("creditScore", BigDecimal.valueOf(score).setScale(2, RoundingMode.HALF_UP));
        out.put("creditLimit", limit);
        out.put("riskLevel", score >= 80 ? "低风险" : score >= 60 ? "中风险" : "高风险");
        out.put("factors", factors);
        return out;
    }
}
