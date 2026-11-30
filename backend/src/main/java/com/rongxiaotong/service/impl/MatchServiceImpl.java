package com.rongxiaotong.service.impl;

import com.rongxiaotong.common.BizUtil;
import com.rongxiaotong.common.BusinessException;
import com.rongxiaotong.common.ResultCode;
import com.rongxiaotong.entity.FinanceApply;
import com.rongxiaotong.entity.MatchGroup;
import com.rongxiaotong.entity.MatchGroupMember;
import com.rongxiaotong.entity.SysUser;
import com.rongxiaotong.mapper.FinanceApplyMapper;
import com.rongxiaotong.mapper.MatchGroupMapper;
import com.rongxiaotong.mapper.MatchGroupMemberMapper;
import com.rongxiaotong.mapper.UserMapper;
import com.rongxiaotong.service.MatchService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** 融资匹配：授信评估、同区域联合组推荐、组确认与匹配结果查询。 */
@Service
public class MatchServiceImpl implements MatchService {

    @Resource
    private MatchGroupMapper matchGroupMapper;
    @Resource
    private MatchGroupMemberMapper memberMapper;
    @Resource
    private FinanceApplyMapper financeApplyMapper;
    @Resource
    private UserMapper userMapper;
    @Resource
    private RiskServiceImpl riskService;
    @Resource
    private FinanceServiceImpl financeService;

    @Override
    public Object evaluate(Long applyid, Map<String, Object> body) {
        long uid = BizUtil.requireLogin();
        FinanceApply apply = financeService.requireApply(applyid);
        if (!BizUtil.isAdmin() && !BizUtil.eq(apply.getFarmerId(), uid)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只能评估自己的融资申请");
        }
        if (BizUtil.nvl(apply.getStatus(), 0) > 1) {
            throw new BusinessException(ResultCode.CONFLICT, "该申请已完成评估，无需重复发起");
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> credit = (Map<String, Object>) riskService.creditOf(apply.getFarmerId(), apply.getAmount());
        apply.setCreditScore((BigDecimal) credit.get("creditScore"));
        apply.setCreditLimit((BigDecimal) credit.get("creditLimit"));
        apply.setStatus(1);
        financeService.save(apply);
        Map<String, Object> out = financeService.view(apply, true);
        out.put("credit", credit);
        out.put("message", "授信评估完成，可发起联合贷款匹配");
        return out;
    }

    @Override
    public Object getMatchRecommend(Long applyid, Map<String, Object> query) {
        FinanceApply apply = financeService.requireApply(applyid);
        SysUser me = userMapper.selectById(apply.getFarmerId());
        String region = me == null ? null : me.getRegion();
        List<FinanceApply> candidates = BizUtil.filter(financeApplyMapper.selectAll(), a ->
                !BizUtil.eq(a.getApplyId(), applyid)
                        && BizUtil.eq(a.getStatus(), 1)
                        && sameRegion(a, region));
        List<Map<String, Object>> rows = new ArrayList<>();
        BigDecimal total = BizUtil.nvl(apply.getAmount());
        for (FinanceApply a : candidates) {
            SysUser u = userMapper.selectById(a.getFarmerId());
            rows.add(BizUtil.m("applyId", a.getApplyId(),
                    "farmerId", a.getFarmerId(),
                    "farmerName", u == null ? "平台用户" : BizUtil.nvl(u.getRealName(), u.getUsername()),
                    "region", u == null ? null : u.getRegion(),
                    "amount", a.getAmount(),
                    "creditScore", a.getCreditScore(),
                    "creditLimit", a.getCreditLimit(),
                    "purpose", a.getPurpose()));
            total = total.add(BizUtil.nvl(a.getAmount()));
        }
        Map<String, Object> out = BizUtil.m("applyId", applyid, "region", region,
                "candidateCount", rows.size(), "targetAmount", total, "candidates", rows);
        if (rows.isEmpty()) {
            out.put("message", "当前区域暂无其他待匹配的融资申请，可稍后再试或单独送审");
        } else {
            out.put("message", "已找到 " + rows.size() + " 个同区域候选申请，可确认组建联合组");
        }
        return out;
    }

    @Override
    public Object confirm(Long groupid, Map<String, Object> body) {
        long uid = BizUtil.requireLogin();
        Long applyId = BizUtil.longVal(body, "applyId");
        if (applyId == null) {
            applyId = BizUtil.longVal(body, "applyid");
        }
        FinanceApply apply = financeService.requireApply(applyId);
        if (!BizUtil.isAdmin() && !BizUtil.eq(apply.getFarmerId(), uid)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只能确认自己的融资申请");
        }
        MatchGroup group;
        boolean reuse = groupid != null && groupid > 0;
        if (reuse) {
            group = matchGroupMapper.selectById(groupid);
            if (group == null) {
                throw new BusinessException(ResultCode.NOT_FOUND, "联合组不存在");
            }
        } else {
            SysUser me = userMapper.selectById(apply.getFarmerId());
            String region = BizUtil.nvl(me == null ? null : me.getRegion(), "未分区");
            LocalDateTime now = LocalDateTime.now();
            group = new MatchGroup();
            group.setGroupName(region + "联合融资组");
            group.setRegion(region);
            group.setTargetAmount(BizUtil.nvl(apply.getAmount()));
            group.setTotalLimit(BizUtil.nvl(apply.getCreditLimit()));
            group.setMemberCount(0);
            group.setStatus(0);
            group.setCreateTime(now);
            group.setUpdateTime(now);
            matchGroupMapper.insert(group);
        }
        boolean exists = memberMapper.selectAll().stream()
                .anyMatch(m -> BizUtil.eq(m.getGroupId(), group.getGroupId())
                        && BizUtil.eq(m.getFarmerId(), apply.getFarmerId()));
        if (!exists) {
            MatchGroupMember member = new MatchGroupMember();
            member.setGroupId(group.getGroupId());
            member.setFarmerId(apply.getFarmerId());
            member.setApplyId(apply.getApplyId());
            member.setMemberLimit(apply.getCreditLimit());
            member.setConfirmStatus(1);
            member.setJoinTime(LocalDateTime.now());
            memberMapper.insert(member);
        }
        List<MatchGroupMember> members = BizUtil.filter(memberMapper.selectAll(),
                m -> BizUtil.eq(m.getGroupId(), group.getGroupId()));
        group.setMemberCount(members.size());
        BigDecimal target = BigDecimal.ZERO;
        BigDecimal limit = BigDecimal.ZERO;
        for (MatchGroupMember m : members) {
            FinanceApply a = m.getApplyId() == null ? null : financeApplyMapper.selectById(m.getApplyId());
            if (a != null) {
                target = target.add(BizUtil.nvl(a.getAmount()));
                limit = limit.add(BizUtil.nvl(a.getCreditLimit()));
            }
        }
        group.setTargetAmount(target);
        group.setTotalLimit(limit);
        group.setStatus(1);
        group.setUpdateTime(LocalDateTime.now());
        matchGroupMapper.updateById(group);

        apply.setGroupId(group.getGroupId());
        apply.setStatus(2);
        financeService.save(apply);
        return getMatchResult(apply.getApplyId(), null);
    }

    @Override
    public Object getMatchResult(Long applyid, Map<String, Object> query) {
        FinanceApply apply = financeService.requireApply(applyid);
        Map<String, Object> out = BizUtil.m("applyId", applyid, "groupId", apply.getGroupId());
        if (apply.getGroupId() == null) {
            out.put("matched", false);
            out.put("message", "尚未加入联合组");
            return out;
        }
        MatchGroup group = matchGroupMapper.selectById(apply.getGroupId());
        if (group == null) {
            out.put("matched", false);
            out.put("message", "联合组数据不存在");
            return out;
        }
        out.put("matched", true);
        out.put("group", groupView(group));
        List<Map<String, Object>> members = new ArrayList<>();
        for (MatchGroupMember m : BizUtil.filter(memberMapper.selectAll(),
                x -> BizUtil.eq(x.getGroupId(), group.getGroupId()))) {
            SysUser u = userMapper.selectById(m.getFarmerId());
            members.add(BizUtil.m("memberId", m.getMemberId(), "farmerId", m.getFarmerId(),
                    "farmerName", u == null ? "平台用户" : BizUtil.nvl(u.getRealName(), u.getUsername()),
                    "applyId", m.getApplyId(), "memberLimit", m.getMemberLimit(),
                    "confirmStatus", m.getConfirmStatus(), "joinTime", BizUtil.ts(m.getJoinTime())));
        }
        out.put("members", members);
        return out;
    }

    private boolean sameRegion(FinanceApply a, String region) {
        if (region == null || region.isEmpty()) {
            return true;
        }
        SysUser u = userMapper.selectById(a.getFarmerId());
        return u == null || u.getRegion() == null || u.getRegion().isEmpty() || region.equals(u.getRegion());
    }

    private Map<String, Object> groupView(MatchGroup g) {
        return BizUtil.m("groupId", g.getGroupId(), "groupName", g.getGroupName(),
                "region", g.getRegion(), "targetAmount", g.getTargetAmount(),
                "totalLimit", g.getTotalLimit(), "memberCount", g.getMemberCount(),
                "status", g.getStatus(), "createTime", BizUtil.ts(g.getCreateTime()));
    }
}
