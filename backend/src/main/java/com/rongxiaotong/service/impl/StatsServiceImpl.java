package com.rongxiaotong.service.impl;

import com.rongxiaotong.common.BizUtil;
import com.rongxiaotong.entity.FinanceApply;
import com.rongxiaotong.entity.Goods;
import com.rongxiaotong.entity.LoanOrder;
import com.rongxiaotong.entity.Question;
import com.rongxiaotong.entity.ShopOrder;
import com.rongxiaotong.entity.SysUser;
import com.rongxiaotong.mapper.FinanceApplyMapper;
import com.rongxiaotong.mapper.GoodsMapper;
import com.rongxiaotong.mapper.LoanOrderMapper;
import com.rongxiaotong.mapper.OrderMapper;
import com.rongxiaotong.mapper.QuestionMapper;
import com.rongxiaotong.mapper.UserMapper;
import com.rongxiaotong.service.StatsService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** 数据统计：平台运营概览与销售统计（按品类、状态、日期聚合）。 */
@Service
public class StatsServiceImpl implements StatsService {

    @Resource
    private UserMapper userMapper;
    @Resource
    private GoodsMapper goodsMapper;
    @Resource
    private OrderMapper orderMapper;
    @Resource
    private FinanceApplyMapper financeApplyMapper;
    @Resource
    private LoanOrderMapper loanOrderMapper;
    @Resource
    private QuestionMapper questionMapper;

    @Override
    public Object overview(Map<String, Object> query) {
        List<SysUser> users = userMapper.selectAll();
        List<Goods> goods = goodsMapper.selectAll();
        List<ShopOrder> orders = orderMapper.selectAll();
        List<FinanceApply> applies = financeApplyMapper.selectAll();
        List<LoanOrder> loans = loanOrderMapper.selectAll();

        long farmers = users.stream().filter(u -> BizUtil.eq(u.getRole(), 1)).count();
        long investors = users.stream().filter(u -> BizUtil.eq(u.getRole(), 2)).count();
        long partners = users.stream().filter(u -> BizUtil.eq(u.getRole(), 3)).count();
        long onSale = goods.stream().filter(g -> BizUtil.eq(g.getStatus(), 1)).count();
        BigDecimal gmv = BigDecimal.ZERO;
        int completedOrders = 0;
        for (ShopOrder o : orders) {
            if (BizUtil.eq(o.getStatus(), 4)) {
                completedOrders++;
                gmv = gmv.add(BizUtil.nvl(o.getPayAmount() == null ? o.getTotalAmount() : o.getPayAmount()));
            }
        }
        BigDecimal appliedAmount = BigDecimal.ZERO;
        BigDecimal loanAmount = BigDecimal.ZERO;
        for (FinanceApply a : applies) {
            appliedAmount = appliedAmount.add(BizUtil.nvl(a.getAmount()));
        }
        for (LoanOrder l : loans) {
            loanAmount = loanAmount.add(BizUtil.nvl(l.getLoanAmount()));
        }
        int[] applyStatus = new int[8];
        for (FinanceApply a : applies) {
            int s = BizUtil.nvl(a.getStatus(), 0);
            if (s >= 0 && s < applyStatus.length) {
                applyStatus[s]++;
            }
        }
        List<Map<String, Object>> applyDistribution = new ArrayList<>();
        for (int i = 0; i < applyStatus.length; i++) {
            applyDistribution.add(BizUtil.m("status", i,
                    "statusText", FinanceServiceImpl.statusText(i), "count", applyStatus[i]));
        }
        return BizUtil.m("totalUsers", users.size(), "farmers", farmers,
                "investors", investors, "partners", partners,
                "totalGoods", goods.size(), "onSaleGoods", onSale,
                "totalOrders", orders.size(), "completedOrders", completedOrders,
                "gmv", gmv,
                "totalFinanceApplies", applies.size(), "appliedAmount", appliedAmount,
                "totalLoans", loans.size(), "loanAmount", loanAmount,
                "totalQuestions", questionMapper.selectAll().size(),
                "applyDistribution", applyDistribution,
                "generatedAt", BizUtil.ts(LocalDateTime.now()));
    }

    @Override
    public Object salesStats(Map<String, Object> query) {
        List<ShopOrder> orders = orderMapper.selectAll();
        List<Goods> goods = goodsMapper.selectAll();
        Map<Long, Goods> goodsById = new LinkedHashMap<>();
        for (Goods g : goods) {
            goodsById.put(g.getGoodsId(), g);
        }

        // 按品类聚合成交额与销量（基于已完成/已发货订单金额）
        Map<String, BigDecimal> amountByCategory = new TreeMap<>();
        Map<String, Integer> countByCategory = new TreeMap<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        int validOrders = 0;
        for (ShopOrder o : orders) {
            int s = BizUtil.nvl(o.getStatus(), 0);
            if (s == 4 || s == 3 || s == 2 || s == 1) {
                BigDecimal amount = BizUtil.nvl(o.getPayAmount() == null ? o.getTotalAmount() : o.getPayAmount());
                totalAmount = totalAmount.add(amount);
                validOrders++;
                String category = "其他";
                for (java.util.Map.Entry<Long, Goods> e : goodsById.entrySet()) {
                    if (BizUtil.eq(e.getValue().getSellerId(), o.getSellerId())) {
                        category = BizUtil.nvl(e.getValue().getCategory(), "其他");
                        break;
                    }
                }
                amountByCategory.merge(category, amount, BigDecimal::add);
                countByCategory.merge(category, 1, Integer::sum);
            }
        }
        List<Map<String, Object>> byCategory = new ArrayList<>();
        for (String c : amountByCategory.keySet()) {
            byCategory.add(BizUtil.m("category", c, "amount", amountByCategory.get(c),
                    "orderCount", countByCategory.getOrDefault(c, 0)));
        }
        byCategory.sort(Comparator.comparing(m -> ((BigDecimal) m.get("amount")), Comparator.reverseOrder()));

        // 近 7 日订单趋势
        Map<String, Integer> trend = new TreeMap<>();
        Map<String, BigDecimal> trendAmount = new TreeMap<>();
        LocalDate today = LocalDate.now();
        for (int i = 6; i >= 0; i--) {
            String key = today.minusDays(i).toString();
            trend.put(key, 0);
            trendAmount.put(key, BigDecimal.ZERO);
        }
        for (ShopOrder o : orders) {
            LocalDateTime t = o.getCreateTime();
            if (t == null) {
                continue;
            }
            String key = t.toLocalDate().toString();
            if (trend.containsKey(key)) {
                trend.merge(key, 1, Integer::sum);
                trendAmount.merge(key,
                        BizUtil.nvl(o.getPayAmount() == null ? o.getTotalAmount() : o.getPayAmount()),
                        BigDecimal::add);
            }
        }
        List<Map<String, Object>> daily = new ArrayList<>();
        for (String d : trend.keySet()) {
            daily.add(BizUtil.m("date", d, "orderCount", trend.get(d), "amount", trendAmount.get(d)));
        }

        // 商品销量排行
        List<Goods> ranked = new ArrayList<>(goods);
        ranked.sort(Comparator.comparing(Goods::getSales, Comparator.nullsLast(Comparator.reverseOrder())));
        List<Map<String, Object>> topGoods = new ArrayList<>();
        for (Goods g : ranked.subList(0, Math.min(5, ranked.size()))) {
            topGoods.add(BizUtil.m("goodsId", g.getGoodsId(), "name", g.getName(),
                    "category", g.getCategory(), "sales", g.getSales(), "price", g.getPrice()));
        }
        return BizUtil.m("validOrders", validOrders, "totalAmount", totalAmount,
                "byCategory", byCategory, "dailyTrend", daily, "topGoods", topGoods,
                "generatedAt", BizUtil.ts(LocalDateTime.now()));
    }
}
