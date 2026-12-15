package com.rongxiaotong.service.impl;

import com.rongxiaotong.common.BizUtil;
import com.rongxiaotong.common.BusinessException;
import com.rongxiaotong.common.ResultCode;
import com.rongxiaotong.entity.Goods;
import com.rongxiaotong.entity.PurchaseDemand;
import com.rongxiaotong.entity.PurchaseResponse;
import com.rongxiaotong.entity.SysUser;
import com.rongxiaotong.mapper.GoodsMapper;
import com.rongxiaotong.mapper.PurchaseMapper;
import com.rongxiaotong.mapper.PurchaseResponseMapper;
import com.rongxiaotong.mapper.UserMapper;
import com.rongxiaotong.service.PurchaseService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/** 采购服务：需求发布、浏览、智能匹配与农户报价响应。 */
@Service
public class PurchaseServiceImpl implements PurchaseService {

    @Resource
    private PurchaseMapper purchaseMapper;
    @Resource
    private PurchaseResponseMapper responseMapper;
    @Resource
    private GoodsMapper goodsMapper;
    @Resource
    private UserMapper userMapper;

    @Override
    public Object purchase(Map<String, Object> body) {
        long uid = BizUtil.requireLogin();
        BizUtil.requireRole(3, 9);
        if (body == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "采购需求内容不能为空");
        }
        String category = BizUtil.str(body, "category");
        BigDecimal quantity = BizUtil.decimal(body, "quantity");
        if (category == null || quantity == null || quantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "采购品类与数量必填，数量需大于 0");
        }
        PurchaseDemand demand = new PurchaseDemand();
        demand.setBuyerId(uid);
        demand.setCategory(category);
        demand.setQuantity(quantity);
        demand.setUnit(BizUtil.str(body, "unit"));
        demand.setPrice(BizUtil.decimal(body, "price"));
        demand.setRegion(BizUtil.str(body, "region"));
        demand.setDeadline(BizUtil.date(body, "deadline"));
        demand.setDescription(BizUtil.str(body, "description"));
        demand.setStatus(0);
        demand.setCreateTime(LocalDateTime.now());
        purchaseMapper.insert(demand);
        return demandView(demand);
    }

    @Override
    public Object listPurchase(Map<String, Object> query) {
        String category = BizUtil.str(query, "category");
        String region = BizUtil.str(query, "region");
        String keyword = BizUtil.str(query, "keyword");
        Integer status = BizUtil.integer(query, "status");
        List<PurchaseDemand> all = BizUtil.filter(purchaseMapper.selectAll(), d ->
                (category == null || category.equals(d.getCategory()))
                        && (region == null || region.equals(d.getRegion()))
                        && (status == null || BizUtil.eq(d.getStatus(), status))
                        && (keyword == null || (d.getDescription() != null && d.getDescription().contains(keyword))
                        || (d.getCategory() != null && d.getCategory().contains(keyword))));
        all.sort(Comparator.comparing(PurchaseDemand::getCreateTime,
                Comparator.nullsLast(Comparator.reverseOrder())));
        return BizUtil.page(all, query, this::demandView);
    }

    @Override
    public Object getPurchaseMatch(Long id, Map<String, Object> query) {
        PurchaseDemand demand = requireDemand(id);
        List<Goods> goods = BizUtil.filter(goodsMapper.selectAll(), g ->
                BizUtil.eq(g.getStatus(), 1)
                        && (demand.getCategory() == null || demand.getCategory().equals(g.getCategory()))
                        && (demand.getRegion() == null || demand.getRegion().isEmpty()
                        || demand.getRegion().equals(g.getRegion())));
        goods.sort(Comparator.comparing(Goods::getSales, Comparator.nullsLast(Comparator.reverseOrder())));
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Goods g : goods) {
            SysUser u = userMapper.selectById(g.getSellerId());
            rows.add(BizUtil.m("goodsId", g.getGoodsId(), "name", g.getName(),
                    "category", g.getCategory(), "price", g.getPrice(),
                    "stock", g.getStock(), "region", g.getRegion(),
                    "sellerName", u == null ? "平台农户" : BizUtil.nvl(u.getRealName(), u.getUsername()),
                    "matchScore", 100 - rows.size()));
        }
        return BizUtil.m("demandId", id, "category", demand.getCategory(),
                "matchCount", rows.size(), "goods", rows,
                "message", rows.isEmpty() ? "暂无匹配商品" : "已匹配 " + rows.size() + " 个在售商品");
    }

    @Override
    public Object respond(Long id, Map<String, Object> body) {
        long uid = BizUtil.requireLogin();
        BizUtil.requireRole(1, 9);
        PurchaseDemand demand = requireDemand(id);
        if (!BizUtil.eq(demand.getStatus(), 0)) {
            throw new BusinessException(ResultCode.CONFLICT, "该需求已关闭，无法响应");
        }
        if (body == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "响应内容不能为空");
        }
        BigDecimal price = BizUtil.decimal(body, "price");
        BigDecimal quantity = BizUtil.decimal(body, "quantity");
        if (price == null || quantity == null || price.compareTo(BigDecimal.ZERO) <= 0
                || quantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "报价与可供数量必须大于 0");
        }
        PurchaseResponse response = new PurchaseResponse();
        response.setDemandId(id);
        response.setFarmerId(uid);
        response.setGoodsId(BizUtil.longVal(body, "goodsId"));
        response.setPrice(price);
        response.setQuantity(quantity);
        response.setNote(BizUtil.str(body, "note"));
        response.setStatus(0);
        response.setCreateTime(LocalDateTime.now());
        responseMapper.insert(response);
        Map<String, Object> out = responseView(response);
        out.put("message", "报价已提交，等待发布方选择");
        return out;
    }

    @Override
    public Object listResponses(Long id, Map<String, Object> query) {
        requireDemand(id);
        return BizUtil.m("demandId", id, "list", responseViews(id), "total", responseViews(id).size());
    }

    @Override
    public Object adoptResponse(Long id, Long responseId, Map<String, Object> body) {
        long uid = BizUtil.requireLogin();
        PurchaseDemand demand = requireDemand(id);
        if (!BizUtil.isAdmin() && !BizUtil.eq(demand.getBuyerId(), uid)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只有需求发布方可采纳报价");
        }
        if (!BizUtil.eq(demand.getStatus(), 0)) {
            throw new BusinessException(ResultCode.CONFLICT, "该需求已关闭");
        }
        PurchaseResponse chosen = responseId == null ? null : responseMapper.selectById(responseId);
        if (chosen == null || !BizUtil.eq(chosen.getDemandId(), id)) {
            throw new BusinessException(ResultCode.NOT_FOUND, "报价记录不存在");
        }
        for (PurchaseResponse r : responseMapper.selectAll()) {
            if (BizUtil.eq(r.getDemandId(), id)) {
                r.setStatus(BizUtil.eq(r.getResponseId(), responseId) ? 1 : 2);
                responseMapper.updateById(r);
            }
        }
        demand.setStatus(1);
        purchaseMapper.updateById(demand);
        return BizUtil.m("message", "已采纳该报价，需求状态更新为已匹配",
                "demandId", id, "responseId", responseId, "demand", demandView(demand));
    }

    public List<Map<String, Object>> responseViews(Long demandId) {
        List<PurchaseResponse> list = BizUtil.filter(responseMapper.selectAll(),
                r -> BizUtil.eq(r.getDemandId(), demandId));
        list.sort(Comparator.comparing(PurchaseResponse::getCreateTime,
                Comparator.nullsLast(Comparator.reverseOrder())));
        List<Map<String, Object>> rows = new ArrayList<>();
        for (PurchaseResponse r : list) {
            rows.add(responseView(r));
        }
        return rows;
    }

    @Override
    public Object closePurchase(Long id) {
        long uid = BizUtil.requireLogin();
        PurchaseDemand demand = requireDemand(id);
        if (!BizUtil.isAdmin() && !BizUtil.eq(demand.getBuyerId(), uid)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只有需求发布方可关闭需求");
        }
        if (!BizUtil.eq(demand.getStatus(), 0)) {
            throw new BusinessException(ResultCode.CONFLICT, "该需求已结束，无需重复关闭");
        }
        demand.setStatus(2);
        purchaseMapper.updateById(demand);
        Map<String, Object> out = demandView(demand);
        out.put("message", "采购需求已关闭");
        return out;
    }

    private PurchaseDemand requireDemand(Long id) {
        PurchaseDemand d = id == null ? null : purchaseMapper.selectById(id);
        if (d == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "采购需求不存在");
        }
        return d;
    }

    private Map<String, Object> responseView(PurchaseResponse r) {
        SysUser u = userMapper.selectById(r.getFarmerId());
        return BizUtil.m("responseId", r.getResponseId(), "demandId", r.getDemandId(),
                "farmerId", r.getFarmerId(),
                "farmerName", u == null ? "平台农户" : BizUtil.nvl(u.getRealName(), u.getUsername()),
                "goodsId", r.getGoodsId(), "price", r.getPrice(), "quantity", r.getQuantity(),
                "note", r.getNote(), "status", r.getStatus(),
                "createTime", BizUtil.ts(r.getCreateTime()));
    }

    private Map<String, Object> demandView(PurchaseDemand d) {
        SysUser u = userMapper.selectById(d.getBuyerId());
        Map<String, Object> out = BizUtil.m("demandId", d.getDemandId(),
                "buyerId", d.getBuyerId(),
                "buyerName", u == null ? "平台合作方" : BizUtil.nvl(u.getRealName(), u.getUsername()),
                "category", d.getCategory(), "quantity", d.getQuantity(), "unit", d.getUnit(),
                "price", d.getPrice(), "region", d.getRegion(), "deadline", BizUtil.ds(d.getDeadline()),
                "description", d.getDescription(), "status", d.getStatus(),
                "statusText", BizUtil.eq(d.getStatus(), 1) ? "已匹配" :
                        BizUtil.eq(d.getStatus(), 2) ? "已关闭" : "进行中",
                "createTime", BizUtil.ts(d.getCreateTime()));
        out.put("responseCount", responseViews(d.getDemandId()).size());
        return out;
    }
}
