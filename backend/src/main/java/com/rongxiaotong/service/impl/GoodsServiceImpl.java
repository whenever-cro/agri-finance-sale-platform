package com.rongxiaotong.service.impl;

import com.rongxiaotong.common.BusinessException;
import com.rongxiaotong.common.PageResult;
import com.rongxiaotong.common.QueryUtil;
import com.rongxiaotong.common.ResultCode;
import com.rongxiaotong.dto.GoodsDTO;
import com.rongxiaotong.entity.Goods;
import com.rongxiaotong.entity.SysUser;
import com.rongxiaotong.mapper.CartMapper;
import com.rongxiaotong.mapper.GoodsMapper;
import com.rongxiaotong.mapper.OrderItemMapper;
import com.rongxiaotong.mapper.UserMapper;
import com.rongxiaotong.security.UserContext;
import com.rongxiaotong.service.GoodsService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 销售服务模块：商品发布、编辑、上下架、分页浏览、搜索与详情。 */
@Service
public class GoodsServiceImpl implements GoodsService {

    @Resource
    private GoodsMapper goodsMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private OrderItemMapper orderItemMapper;

    @Resource
    private CartMapper cartMapper;

    @Override
    public Object goods(GoodsDTO body) {
        Long uid = requireLogin();
        Integer role = UserContext.getRole();
        if (role == null || role != 1) {
            throw new BusinessException(ResultCode.FORBIDDEN, "仅农户可发布商品");
        }
        if (body == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "商品信息不能为空");
        }
        String name = QueryUtil.trim(body.getName());
        String category = QueryUtil.trim(body.getCategory());
        if (name == null || name.isEmpty() || category == null || category.isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "商品名称与品类不能为空");
        }
        if (body.getPrice() == null || body.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "商品价格必须大于 0");
        }
        if (body.getStock() == null || body.getStock() < 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "库存不能为负数");
        }
        LocalDateTime now = LocalDateTime.now();
        Goods goods = new Goods();
        goods.setSellerId(uid);
        goods.setName(name);
        goods.setCategory(category);
        goods.setPrice(body.getPrice());
        goods.setUnit(QueryUtil.trim(body.getUnit()));
        goods.setStock(body.getStock());
        goods.setCoverUrl(QueryUtil.trim(body.getImageUrl()));
        goods.setDescription(QueryUtil.trim(body.getDescription()));
        goods.setRegion(QueryUtil.trim(body.getRegion()));
        goods.setStatus(1);
        goods.setSales(0);
        goods.setCreateTime(now);
        goods.setUpdateTime(now);
        goodsMapper.insert(goods);
        return detailMap(goods);
    }

    @Override
    public Object updateGoods(Long id, Map<String, Object> body) {
        Goods goods = requireOwned(id);
        if (body == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "修改内容不能为空");
        }
        String name = QueryUtil.str(body, "name");
        String category = QueryUtil.str(body, "category");
        String price = QueryUtil.str(body, "price");
        String unit = QueryUtil.str(body, "unit");
        String region = QueryUtil.str(body, "region");
        String description = QueryUtil.str(body, "description");
        String coverUrl = QueryUtil.str(body, "coverUrl");
        if (coverUrl == null) {
            coverUrl = QueryUtil.str(body, "imageUrl");
        }
        Integer stock = QueryUtil.integer(body, "stock", null);
        if (name != null) {
            goods.setName(name);
        }
        if (category != null) {
            goods.setCategory(category);
        }
        if (price != null) {
            try {
                BigDecimal p = new BigDecimal(price);
                if (p.compareTo(BigDecimal.ZERO) <= 0) {
                    throw new BusinessException(ResultCode.BAD_REQUEST, "商品价格必须大于 0");
                }
                goods.setPrice(p);
            } catch (NumberFormatException e) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "商品价格格式不正确");
            }
        }
        if (stock != null) {
            if (stock < 0) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "库存不能为负数");
            }
            goods.setStock(stock);
        }
        if (unit != null) {
            goods.setUnit(unit);
        }
        if (region != null) {
            goods.setRegion(region);
        }
        if (description != null) {
            goods.setDescription(description);
        }
        if (coverUrl != null) {
            goods.setCoverUrl(coverUrl);
        }
        goods.setUpdateTime(LocalDateTime.now());
        goodsMapper.updateById(goods);
        return detailMap(goods);
    }

    @Override
    public Object updateGoodsStatus(Long id, Map<String, Object> body) {
        Goods goods = requireOwned(id);
        Integer status = QueryUtil.integer(body, "status", null);
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "status 只能为 0（下架）或 1（上架）");
        }
        goods.setStatus(status);
        goods.setUpdateTime(LocalDateTime.now());
        goodsMapper.updateById(goods);
        return detailMap(goods);
    }

    @Override
    public Object listGoods(Map<String, Object> query) {
        return page(query, false);
    }

    @Override
    public Object listGoodsSearch(Map<String, Object> query) {
        return page(query, true);
    }

    @Override
    public Object getGoods(Long id, Map<String, Object> query) {
        Goods goods = id == null ? null : goodsMapper.selectById(id);
        if (goods == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "商品不存在或已下架");
        }
        return detailMap(goods);
    }

    @Override
    public Object listMyGoods(Map<String, Object> query) {
        Long uid = requireLogin();
        int page = QueryUtil.page(query);
        int size = QueryUtil.size(query);
        Integer status = QueryUtil.integer(query, "status", null);
        int offset = (page - 1) * size;
        List<Goods> list = goodsMapper.selectPage(null, null, status, uid, "newest", offset, size);
        long total = goodsMapper.countPage(null, null, status, uid);
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Goods goods : list) {
            rows.add(detailMap(goods));
        }
        return PageResult.of(rows, total, page, size);
    }

    @Override
    public Object deleteGoods(Long id) {
        Goods goods = requireOwned(id);
        boolean ordered = orderItemMapper.selectAll().stream()
                .anyMatch(item -> item.getGoodsId() != null && item.getGoodsId().equals(id));
        if (ordered) {
            throw new BusinessException(ResultCode.CONFLICT, "该商品已产生订单记录，请改为下架而非删除");
        }
        cartMapper.selectAll().stream()
                .filter(c -> c.getGoodsId() != null && c.getGoodsId().equals(id))
                .forEach(c -> cartMapper.deleteById(c.getCartId()));
        goodsMapper.deleteById(id);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("goodsId", id);
        out.put("name", goods.getName());
        out.put("message", "商品已删除");
        return out;
    }

    private Object page(Map<String, Object> query, boolean search) {
        int page = QueryUtil.page(query);
        int size = QueryUtil.size(query);
        String keyword = QueryUtil.str(query, "keyword");
        if (keyword == null) {
            keyword = QueryUtil.str(query, "q");
        }
        if (search && keyword == null) {
            keyword = QueryUtil.str(query, "name");
        }
        String category = QueryUtil.str(query, "category");
        String sort = QueryUtil.str(query, "sort");
        String orderBy;
        if ("price_asc".equals(sort)) {
            orderBy = "price_asc";
        } else if ("price_desc".equals(sort)) {
            orderBy = "price_desc";
        } else if ("sales".equals(sort)) {
            orderBy = "sales";
        } else {
            orderBy = "newest";
        }
        int offset = (page - 1) * size;
        List<Goods> list = goodsMapper.selectPage(keyword, category, 1, null, orderBy, offset, size);
        long total = goodsMapper.countPage(keyword, category, 1, null);
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Goods goods : list) {
            rows.add(detailMap(goods));
        }
        return PageResult.of(rows, total, page, size);
    }

    private Goods requireOwned(Long id) {
        Goods goods = id == null ? null : goodsMapper.selectById(id);
        if (goods == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "商品不存在");
        }
        Long uid = UserContext.getUserId();
        Integer role = UserContext.getRole();
        boolean admin = role != null && role == 9;
        if (!admin && (uid == null || !uid.equals(goods.getSellerId()))) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只能操作自己发布的商品");
        }
        return goods;
    }

    private Long requireLogin() {
        Long uid = UserContext.getUserId();
        if (uid == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "请先登录");
        }
        return uid;
    }

    private Map<String, Object> detailMap(Goods goods) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("goodsId", goods.getGoodsId());
        m.put("sellerId", goods.getSellerId());
        m.put("name", goods.getName());
        m.put("category", goods.getCategory());
        m.put("price", goods.getPrice());
        m.put("unit", goods.getUnit());
        m.put("stock", goods.getStock());
        m.put("coverUrl", goods.getCoverUrl());
        m.put("description", goods.getDescription());
        m.put("region", goods.getRegion());
        m.put("status", goods.getStatus());
        m.put("sales", goods.getSales());
        m.put("createTime", goods.getCreateTime() == null ? null : goods.getCreateTime().toString());
        m.put("updateTime", goods.getUpdateTime() == null ? null : goods.getUpdateTime().toString());
        SysUser seller = goods.getSellerId() == null ? null : userMapper.selectById(goods.getSellerId());
        String sellerName = "平台用户";
        if (seller != null) {
            sellerName = seller.getRealName() == null || seller.getRealName().isEmpty()
                    ? seller.getUsername() : seller.getRealName();
        }
        m.put("sellerName", sellerName);
        return m;
    }
}
