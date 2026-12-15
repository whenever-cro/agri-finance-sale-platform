package com.rongxiaotong.service.impl;

import com.rongxiaotong.common.BizUtil;
import com.rongxiaotong.common.BusinessException;
import com.rongxiaotong.common.ResultCode;
import com.rongxiaotong.entity.FinanceApply;
import com.rongxiaotong.entity.Expert;
import com.rongxiaotong.entity.Goods;
import com.rongxiaotong.entity.LoanOrder;
import com.rongxiaotong.entity.SysUser;
import com.rongxiaotong.mapper.ExpertMapper;
import com.rongxiaotong.mapper.FinanceApplyMapper;
import com.rongxiaotong.mapper.GoodsMapper;
import com.rongxiaotong.mapper.LoanOrderMapper;
import com.rongxiaotong.mapper.UserMapper;
import com.rongxiaotong.service.AdminService;
import com.rongxiaotong.service.StatsService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/** 管理后台：用户/商品/融资/合作方管理与运营统计。 */
@Service
public class AdminServiceImpl implements AdminService {

    @Resource
    private UserMapper userMapper;
    @Resource
    private GoodsMapper goodsMapper;
    @Resource
    private FinanceApplyMapper financeApplyMapper;
    @Resource
    private LoanOrderMapper loanOrderMapper;
    @Resource
    private StatsService statsService;
    @Resource
    private FinanceServiceImpl financeService;
    @Resource
    private ExpertMapper expertMapper;

    @Override
    public Object listAdminUsers(Map<String, Object> query) {
        BizUtil.requireRole(9);
        Integer role = BizUtil.integer(query, "role");
        Integer status = BizUtil.integer(query, "status");
        String keyword = BizUtil.str(query, "keyword");
        List<SysUser> all = BizUtil.filter(userMapper.selectAll(), u ->
                (role == null || BizUtil.eq(u.getRole(), role))
                        && (status == null || BizUtil.eq(u.getStatus(), status))
                        && (keyword == null || (u.getUsername() != null && u.getUsername().contains(keyword))
                        || (u.getRealName() != null && u.getRealName().contains(keyword))));
        all.sort(Comparator.comparing(SysUser::getUserId,
                Comparator.nullsLast(Comparator.naturalOrder())));
        return BizUtil.page(all, query, this::userView);
    }

    @Override
    public Object updateUsersStatus(Long id, Map<String, Object> body) {
        BizUtil.requireRole(9);
        SysUser user = id == null ? null : userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }
        Integer status = BizUtil.integer(body, "status");
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "status 只能为 0（禁用）或 1（正常）");
        }
        if (BizUtil.eq(user.getRole(), 9)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "不能禁用管理员账号");
        }
        user.setStatus(status);
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
        return userView(user);
    }

    @Override
    public Object listAdminGoods(Map<String, Object> query) {
        BizUtil.requireRole(9);
        Integer status = BizUtil.integer(query, "status");
        String keyword = BizUtil.str(query, "keyword");
        List<Goods> all = BizUtil.filter(goodsMapper.selectAll(), g ->
                (status == null || BizUtil.eq(g.getStatus(), status))
                        && (keyword == null || (g.getName() != null && g.getName().contains(keyword))));
        all.sort(Comparator.comparing(Goods::getCreateTime,
                Comparator.nullsLast(Comparator.reverseOrder())));
        return BizUtil.page(all, query, g -> {
            SysUser u = userMapper.selectById(g.getSellerId());
            return BizUtil.m("goodsId", g.getGoodsId(), "sellerId", g.getSellerId(),
                    "sellerName", u == null ? "平台用户" : BizUtil.nvl(u.getRealName(), u.getUsername()),
                    "name", g.getName(), "category", g.getCategory(), "price", g.getPrice(),
                    "stock", g.getStock(), "sales", g.getSales(), "status", g.getStatus(),
                    "statusText", BizUtil.eq(g.getStatus(), 1) ? "上架" :
                            BizUtil.eq(g.getStatus(), 2) ? "违规下架" : "下架",
                    "createTime", BizUtil.ts(g.getCreateTime()));
        });
    }

    @Override
    public Object updateGoodsTakedown(Long id, Map<String, Object> body) {
        BizUtil.requireRole(9);
        Goods goods = id == null ? null : goodsMapper.selectById(id);
        if (goods == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "商品不存在");
        }
        Integer status = BizUtil.integer(body, "status");
        if (status != null && status == 1) {
            goods.setStatus(1);
        } else {
            goods.setStatus(2);
        }
        goods.setUpdateTime(LocalDateTime.now());
        goodsMapper.updateById(goods);
        Map<String, Object> out = BizUtil.m("goodsId", id, "status", goods.getStatus());
        out.put("reason", BizUtil.str(body, "reason"));
        out.put("message", "商品状态已更新");
        return out;
    }

    @Override
    public Object listAdminFinance(Map<String, Object> query) {
        BizUtil.requireRole(9);
        Integer status = BizUtil.integer(query, "status");
        List<FinanceApply> all = BizUtil.filter(financeApplyMapper.selectAll(), a ->
                status == null || BizUtil.eq(a.getStatus(), status));
        all.sort(Comparator.comparing(FinanceApply::getSubmitTime,
                Comparator.nullsLast(Comparator.reverseOrder())));
        return BizUtil.page(all, query, a -> {
            Map<String, Object> m = financeService.view(a, true);
            LoanOrder loan = loanOrderMapper.selectAll().stream()
                    .filter(l -> BizUtil.eq(l.getApplyId(), a.getApplyId())).findFirst().orElse(null);
            m.put("loanId", loan == null ? null : loan.getLoanId());
            m.put("loanAmount", loan == null ? null : loan.getLoanAmount());
            return m;
        });
    }

    @Override
    public Object listAdminPartners(Map<String, Object> query) {
        BizUtil.requireRole(9);
        Integer verifyStatus = BizUtil.integer(query, "verifyStatus");
        List<SysUser> all = BizUtil.filter(userMapper.selectAll(), u ->
                BizUtil.eq(u.getRole(), 3)
                        && (verifyStatus == null || BizUtil.eq(u.getVerifyStatus(), verifyStatus)));
        all.sort(Comparator.comparing(SysUser::getUserId,
                Comparator.nullsLast(Comparator.naturalOrder())));
        return BizUtil.page(all, query, this::userView);
    }

    @Override
    public Object updatePartnersAudit(Long id, Map<String, Object> body) {
        BizUtil.requireRole(9);
        SysUser user = id == null ? null : userMapper.selectById(id);
        if (user == null || !BizUtil.eq(user.getRole(), 3)) {
            throw new BusinessException(ResultCode.NOT_FOUND, "合作方账号不存在");
        }
        if (body == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "审核内容不能为空");
        }
        Integer result = BizUtil.integer(body, "result");
        if (result == null) {
            String decision = BizUtil.str(body, "decision");
            result = "pass".equalsIgnoreCase(decision) || "通过".equals(decision) ? 2 : 3;
        }
        if (result != 2 && result != 3) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "审核结果只能为 2（通过）或 3（驳回）");
        }
        user.setVerifyStatus(result);
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
        Map<String, Object> out = userView(user);
        out.put("message", result == 2 ? "合作方审核通过" : "合作方审核驳回");
        out.put("opinion", BizUtil.str(body, "opinion"));
        return out;
    }

    @Override
    public Object listAdminStats(Map<String, Object> query) {
        BizUtil.requireRole(9);
        String type = BizUtil.nvl(BizUtil.str(query, "type"), "overview");
        if ("sales".equals(type)) {
            return statsService.salesStats(query);
        }
        return statsService.overview(query);
    }

    @Override
    public Object listAdminVerify(Map<String, Object> query) {
        BizUtil.requireRole(9);
        Integer verifyStatus = BizUtil.integer(query, "verifyStatus");
        Integer role = BizUtil.integer(query, "role");
        List<SysUser> all = BizUtil.filter(userMapper.selectAll(), u ->
                !BizUtil.eq(u.getRole(), 9)
                        && (role == null || BizUtil.eq(u.getRole(), role))
                        && (verifyStatus == null || BizUtil.eq(u.getVerifyStatus(), verifyStatus)));
        all.sort(Comparator.comparing(SysUser::getUserId,
                Comparator.nullsLast(Comparator.naturalOrder())));
        return BizUtil.page(all, query, this::userView);
    }

    @Override
    public Object updateVerifyAudit(Long id, Map<String, Object> body) {
        BizUtil.requireRole(9);
        SysUser user = id == null ? null : userMapper.selectById(id);
        if (user == null || BizUtil.eq(user.getRole(), 9)) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }
        if (body == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "审核内容不能为空");
        }
        Integer result = BizUtil.integer(body, "result");
        if (result == null) {
            String decision = BizUtil.str(body, "decision");
            result = "pass".equalsIgnoreCase(decision) || "通过".equals(decision) ? 2 : 3;
        }
        if (result != 2 && result != 3) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "审核结果只能为 2（通过）或 3（驳回）");
        }
        user.setVerifyStatus(result);
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
        Map<String, Object> out = userView(user);
        out.put("message", result == 2 ? "实名认证审核通过" : "实名认证已驳回");
        out.put("opinion", BizUtil.str(body, "opinion"));
        return out;
    }

    @Override
    public Object listAdminExperts(Map<String, Object> query) {
        BizUtil.requireRole(9);
        Integer status = BizUtil.integer(query, "status");
        List<Expert> all = BizUtil.filter(expertMapper.selectAll(),
                e -> status == null || BizUtil.eq(e.getStatus(), status));
        all.sort(Comparator.comparing(Expert::getExpertId,
                Comparator.nullsLast(Comparator.naturalOrder())));
        return BizUtil.page(all, query, this::expertView);
    }

    @Override
    public Object updateExpertStatus(Long id, Map<String, Object> body) {
        BizUtil.requireRole(9);
        Expert expert = id == null ? null : expertMapper.selectById(id);
        if (expert == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "专家不存在");
        }
        Integer status = body == null ? null : BizUtil.integer(body, "status");
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "状态只能为 0（停用）或 1（启用）");
        }
        expert.setStatus(status);
        expertMapper.updateById(expert);
        Map<String, Object> out = expertView(expert);
        out.put("message", status == 1 ? "专家已启用" : "专家已停用");
        return out;
    }

    private Map<String, Object> expertView(Expert e) {
        SysUser u = e.getUserId() == null ? null : userMapper.selectById(e.getUserId());
        return BizUtil.m("expertId", e.getExpertId(), "userId", e.getUserId(),
                "name", e.getName(), "field", e.getField(), "title", e.getTitle(),
                "intro", e.getIntro(), "rating", e.getRating(),
                "answeredCount", e.getAnsweredCount(), "status", e.getStatus(),
                "statusText", BizUtil.eq(e.getStatus(), 1) ? "正常" : "已停用",
                "accountName", u == null ? null : BizUtil.nvl(u.getRealName(), u.getUsername()));
    }

    private Map<String, Object> userView(SysUser u) {
        Map<String, Object> m = AuthServiceImpl.view(u);
        String[] roles = {"", "农户", "投资方", "合作方", "", "", "", "", "", "管理员"};
        int r = BizUtil.nvl(u.getRole(), 0);
        m.put("roleName", r >= 0 && r < roles.length ? roles[r] : "未知");
        m.put("verifyStatusText", BizUtil.eq(u.getVerifyStatus(), 2) ? "已认证" :
                BizUtil.eq(u.getVerifyStatus(), 1) ? "待审核" :
                        BizUtil.eq(u.getVerifyStatus(), 3) ? "已驳回" : "未认证");
        m.put("updatedAt", BizUtil.ts(u.getUpdatedAt()));
        return m;
    }

    /** 供统计模块复用：全量用户。 */
    public List<SysUser> allUsers() {
        return new ArrayList<>(userMapper.selectAll());
    }
}
