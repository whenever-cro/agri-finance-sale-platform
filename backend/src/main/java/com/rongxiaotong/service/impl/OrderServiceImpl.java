package com.rongxiaotong.service.impl;

import com.rongxiaotong.common.BizUtil;
import com.rongxiaotong.common.BusinessException;
import com.rongxiaotong.common.ResultCode;
import com.rongxiaotong.dto.OrderCreateDTO;
import com.rongxiaotong.entity.Cart;
import com.rongxiaotong.entity.Goods;
import com.rongxiaotong.entity.OrderItem;
import com.rongxiaotong.entity.ShopOrder;
import com.rongxiaotong.entity.SysUser;
import com.rongxiaotong.mapper.CartMapper;
import com.rongxiaotong.mapper.GoodsMapper;
import com.rongxiaotong.mapper.OrderItemMapper;
import com.rongxiaotong.mapper.OrderMapper;
import com.rongxiaotong.mapper.UserMapper;
import com.rongxiaotong.service.OrderService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/** 销售订单：购物车、下单、模拟支付、状态流转（接单/发货/收货/取消）与统计。 */
@Service
public class OrderServiceImpl implements OrderService {

    private static final String[] STATUS_TEXT = {
            "待付款", "待接单", "已接单", "已发货", "已完成", "已取消", "已拒单"
    };

    @Resource
    private OrderMapper orderMapper;
    @Resource
    private OrderItemMapper orderItemMapper;
    @Resource
    private CartMapper cartMapper;
    @Resource
    private GoodsMapper goodsMapper;
    @Resource
    private UserMapper userMapper;

    @Override
    public Object cart(Map<String, Object> body) {
        long uid = BizUtil.requireLogin();
        if (body == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "购物车内容不能为空");
        }
        Long goodsId = BizUtil.longVal(body, "goodsId");
        int quantity = BizUtil.integer(body, "quantity", 1);
        Goods goods = goodsId == null ? null : goodsMapper.selectById(goodsId);
        if (goods == null || !BizUtil.eq(goods.getStatus(), 1)) {
            throw new BusinessException(ResultCode.NOT_FOUND, "商品不存在或已下架");
        }
        if (quantity <= 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "购买数量必须大于 0");
        }
        Cart exist = cartMapper.selectAll().stream()
                .filter(c -> BizUtil.eq(c.getBuyerId(), uid) && BizUtil.eq(c.getGoodsId(), goodsId))
                .findFirst().orElse(null);
        LocalDateTime now = LocalDateTime.now();
        if (exist != null) {
            exist.setQuantity(exist.getQuantity() + quantity);
            exist.setUpdateTime(now);
            cartMapper.updateById(exist);
            return cartView(exist);
        }
        Cart cart = new Cart();
        cart.setBuyerId(uid);
        cart.setGoodsId(goodsId);
        cart.setQuantity(quantity);
        cart.setCreateTime(now);
        cart.setUpdateTime(now);
        cartMapper.insert(cart);
        return cartView(cart);
    }

    @Override
    public Object listCart(Map<String, Object> query) {
        long uid = BizUtil.requireLogin();
        List<Map<String, Object>> rows = cartViews(uid);
        return BizUtil.m("list", rows, "total", rows.size(), "totalAmount", cartTotal(uid));
    }

    @Override
    public Object deleteCart(Long id, Map<String, Object> body) {
        long uid = BizUtil.requireLogin();
        removeCart(id, uid);
        return BizUtil.m("message", "已移出购物车", "cartId", id);
    }

    @Override
    public Object updateCart(Long id, Map<String, Object> body) {
        long uid = BizUtil.requireLogin();
        Cart cart = id == null ? null : cartMapper.selectById(id);
        if (cart == null || !BizUtil.eq(cart.getBuyerId(), uid)) {
            throw new BusinessException(ResultCode.NOT_FOUND, "购物车条目不存在");
        }
        Integer quantity = body == null ? null : BizUtil.integer(body, "quantity");
        if (quantity == null || quantity <= 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "购买数量必须大于 0");
        }
        Goods goods = cart.getGoodsId() == null ? null : goodsMapper.selectById(cart.getGoodsId());
        if (goods == null || !BizUtil.eq(goods.getStatus(), 1)) {
            throw new BusinessException(ResultCode.NOT_FOUND, "商品不存在或已下架");
        }
        int stock = BizUtil.nvl(goods.getStock(), 0);
        if (quantity > stock) {
            throw new BusinessException(ResultCode.CONFLICT,
                    "「" + goods.getName() + "」库存不足，当前库存 " + stock);
        }
        cart.setQuantity(quantity);
        cart.setUpdateTime(LocalDateTime.now());
        cartMapper.updateById(cart);
        return cartView(cart);
    }

    @Override
    public Object orders(OrderCreateDTO body) {
        long uid = BizUtil.requireLogin();
        if (body == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "订单内容不能为空");
        }
        List<Cart> items = new ArrayList<>();
        Long goodsId = body.getGoodsId();
        int quantity = body.getQuantity() == null ? 1 : body.getQuantity();
        if (goodsId != null) {
            Cart c = new Cart();
            c.setGoodsId(goodsId);
            c.setQuantity(quantity);
            items.add(c);
        } else {
            items.addAll(BizUtil.filter(cartMapper.selectAll(), c -> BizUtil.eq(c.getBuyerId(), uid)));
        }
        if (items.isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "购物车为空，请先添加商品");
        }
        String address = body.getAddress();
        if (address == null || address.trim().isEmpty()) {
            SysUser u = userMapper.selectById(uid);
            address = u == null || u.getRegion() == null ? "请在个人中心完善收货地址" : u.getRegion();
        }
        BigDecimal total = BigDecimal.ZERO;
        Long sellerId = null;
        List<OrderItem> orderItems = new ArrayList<>();
        for (Cart c : items) {
            Goods g = c.getGoodsId() == null ? null : goodsMapper.selectById(c.getGoodsId());
            if (g == null || !BizUtil.eq(g.getStatus(), 1)) {
                throw new BusinessException(ResultCode.NOT_FOUND, "商品不存在或已下架");
            }
            int qty = c.getQuantity() == null ? 1 : c.getQuantity();
            int stock = BizUtil.nvl(g.getStock(), 0);
            if (qty <= 0 || qty > stock) {
                throw new BusinessException(ResultCode.CONFLICT, "「" + g.getName() + "」库存不足，当前库存 " + stock);
            }
            if (sellerId == null) {
                sellerId = g.getSellerId();
            }
            BigDecimal subtotal = g.getPrice().multiply(BigDecimal.valueOf(qty));
            total = total.add(subtotal);
            OrderItem oi = new OrderItem();
            oi.setGoodsId(g.getGoodsId());
            oi.setGoodsName(g.getName());
            oi.setPrice(g.getPrice());
            oi.setQuantity(qty);
            oi.setSubtotal(subtotal);
            orderItems.add(oi);
            g.setStock(stock - qty);
            goodsMapper.updateById(g);
        }
        LocalDateTime now = LocalDateTime.now();
        ShopOrder order = new ShopOrder();
        order.setOrderNo("RXT" + System.currentTimeMillis());
        order.setBuyerId(uid);
        order.setSellerId(sellerId);
        order.setTotalAmount(total);
        order.setAddress(address);
        order.setStatus(0);
        order.setCreateTime(now);
        orderMapper.insert(order);
        for (OrderItem oi : orderItems) {
            oi.setOrderId(order.getOrderId());
            orderItemMapper.insert(oi);
        }
        if (goodsId == null) {
            for (Cart c : items) {
                if (c.getCartId() != null) {
                    cartMapper.deleteById(c.getCartId());
                }
            }
        }
        Map<String, Object> out = orderView(order);
        out.put("items", itemViews(order.getOrderId()));
        return out;
    }

    @Override
    public Object pay(Long id, Map<String, Object> body) {
        ShopOrder order = requireOrder(id);
        if (!BizUtil.eq(order.getBuyerId(), BizUtil.requireLogin())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只能支付自己的订单");
        }
        if (!BizUtil.eq(order.getStatus(), 0)) {
            throw new BusinessException(ResultCode.CONFLICT, "订单当前状态不可支付");
        }
        order.setStatus(1);
        order.setPayAmount(BizUtil.decimal(body, "payAmount") == null
                ? order.getTotalAmount() : BizUtil.decimal(body, "payAmount"));
        order.setPayTime(LocalDateTime.now());
        orderMapper.updateById(order);
        return orderView(order);
    }

    @Override
    public Object listOrders(Map<String, Object> query) {
        long uid = BizUtil.requireLogin();
        String scope = BizUtil.nvl(BizUtil.str(query, "scope"), "buyer");
        Integer status = BizUtil.integer(query, "status");
        List<ShopOrder> all = BizUtil.filter(orderMapper.selectAll(), o -> {
            boolean owner = "seller".equals(scope) ? BizUtil.eq(o.getSellerId(), uid)
                    : "all".equals(scope) && BizUtil.isAdmin() ? true
                    : BizUtil.eq(o.getBuyerId(), uid);
            return owner && (status == null || BizUtil.eq(o.getStatus(), status));
        });
        all.sort(Comparator.comparing(ShopOrder::getCreateTime,
                Comparator.nullsLast(Comparator.reverseOrder())));
        return BizUtil.page(all, query, o -> {
            Map<String, Object> m = orderView(o);
            m.put("items", itemViews(o.getOrderId()));
            return m;
        });
    }

    @Override
    public Object updateOrdersCancel(Long id, Map<String, Object> body) {
        ShopOrder order = requireOrder(id);
        long uid = BizUtil.requireLogin();
        if (!BizUtil.eq(order.getBuyerId(), uid) && !BizUtil.isAdmin()) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只能取消自己的订单");
        }
        int status = BizUtil.nvl(order.getStatus(), 0);
        if (status != 0 && status != 1) {
            throw new BusinessException(ResultCode.CONFLICT, "订单已进入履约流程，不可取消");
        }
        restoreStock(order);
        order.setStatus(5);
        orderMapper.updateById(order);
        return orderView(order);
    }

    @Override
    public Object updateOrdersAccept(Long id, Map<String, Object> body) {
        ShopOrder order = requireOrder(id);
        requireSeller(order);
        if (!BizUtil.eq(order.getStatus(), 1)) {
            throw new BusinessException(ResultCode.CONFLICT, "订单不是待接单状态");
        }
        String accept = BizUtil.nvl(BizUtil.str(body, "accept"), "true");
        boolean yes = !"false".equalsIgnoreCase(accept) && !"0".equals(accept) && !"reject".equalsIgnoreCase(accept);
        if (yes) {
            order.setStatus(2);
            order.setAcceptTime(LocalDateTime.now());
        } else {
            restoreStock(order);
            order.setStatus(6);
        }
        orderMapper.updateById(order);
        return orderView(order);
    }

    @Override
    public Object updateOrdersShip(Long id, Map<String, Object> body) {
        ShopOrder order = requireOrder(id);
        requireSeller(order);
        if (!BizUtil.eq(order.getStatus(), 2)) {
            throw new BusinessException(ResultCode.CONFLICT, "订单不是已接单状态，不能发货");
        }
        order.setStatus(3);
        order.setShipTime(LocalDateTime.now());
        order.setLogisticsCompany(BizUtil.nvl(BizUtil.str(body, "logisticsCompany"), "平台物流"));
        order.setTrackingNo(BizUtil.nvl(BizUtil.str(body, "trackingNo"), "RXT" + System.currentTimeMillis()));
        orderMapper.updateById(order);
        return orderView(order);
    }

    @Override
    public Object updateOrdersConfirm(Long id, Map<String, Object> body) {
        ShopOrder order = requireOrder(id);
        long uid = BizUtil.requireLogin();
        if (!BizUtil.eq(order.getBuyerId(), uid) && !BizUtil.isAdmin()) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只能确认自己的订单");
        }
        if (!BizUtil.eq(order.getStatus(), 3)) {
            throw new BusinessException(ResultCode.CONFLICT, "订单尚未发货");
        }
        order.setStatus(4);
        order.setFinishTime(LocalDateTime.now());
        orderMapper.updateById(order);
        for (OrderItem oi : BizUtil.filter(orderItemMapper.selectAll(),
                x -> BizUtil.eq(x.getOrderId(), id))) {
            Goods g = oi.getGoodsId() == null ? null : goodsMapper.selectById(oi.getGoodsId());
            if (g != null) {
                g.setSales(BizUtil.nvl(g.getSales(), 0) + BizUtil.nvl(oi.getQuantity(), 0));
                goodsMapper.updateById(g);
            }
        }
        return orderView(order);
    }

    @Override
    public Object listOrdersStats(Map<String, Object> query) {
        long uid = BizUtil.requireLogin();
        List<ShopOrder> all = orderMapper.selectAll();
        List<ShopOrder> mine = BizUtil.filter(all, o -> BizUtil.isAdmin()
                || BizUtil.eq(o.getBuyerId(), uid) || BizUtil.eq(o.getSellerId(), uid));
        int[] counts = new int[STATUS_TEXT.length];
        BigDecimal revenue = BigDecimal.ZERO;
        for (ShopOrder o : mine) {
            int s = BizUtil.nvl(o.getStatus(), 0);
            if (s >= 0 && s < counts.length) {
                counts[s]++;
            }
            if (s == 4) {
                revenue = revenue.add(BizUtil.nvl(o.getPayAmount() == null ? o.getTotalAmount() : o.getPayAmount()));
            }
        }
        List<Map<String, Object>> byStatus = new ArrayList<>();
        for (int i = 0; i < STATUS_TEXT.length; i++) {
            byStatus.add(BizUtil.m("status", i, "statusText", STATUS_TEXT[i], "count", counts[i]));
        }
        return BizUtil.m("totalOrders", mine.size(), "completedOrders", counts[4],
                "totalRevenue", revenue, "byStatus", byStatus);
    }

    public List<Map<String, Object>> cartViews(long uid) {
        List<Cart> carts = BizUtil.filter(cartMapper.selectAll(), c -> BizUtil.eq(c.getBuyerId(), uid));
        List<Map<String, Object>> rows = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (Cart c : carts) {
            Map<String, Object> m = cartView(c);
            Goods g = c.getGoodsId() == null ? null : goodsMapper.selectById(c.getGoodsId());
            if (g != null) {
                m.put("name", g.getName());
                m.put("price", g.getPrice());
                m.put("coverUrl", g.getCoverUrl());
                m.put("unit", g.getUnit());
                m.put("stock", g.getStock());
                m.put("subtotal", g.getPrice().multiply(BigDecimal.valueOf(BizUtil.nvl(c.getQuantity(), 0))));
                total = total.add((BigDecimal) m.get("subtotal"));
            }
            rows.add(m);
        }
        return rows;
    }

    public BigDecimal cartTotal(long uid) {
        BigDecimal total = BigDecimal.ZERO;
        for (Map<String, Object> m : cartViews(uid)) {
            Object st = m.get("subtotal");
            if (st instanceof BigDecimal) {
                total = total.add((BigDecimal) st);
            }
        }
        return total;
    }

    public int removeCart(Long cartId, long uid) {
        Cart c = cartId == null ? null : cartMapper.selectById(cartId);
        if (c == null || !BizUtil.eq(c.getBuyerId(), uid)) {
            throw new BusinessException(ResultCode.NOT_FOUND, "购物车条目不存在");
        }
        return cartMapper.deleteById(cartId);
    }

    private void restoreStock(ShopOrder order) {
        for (OrderItem oi : BizUtil.filter(orderItemMapper.selectAll(),
                x -> BizUtil.eq(x.getOrderId(), order.getOrderId()))) {
            Goods g = oi.getGoodsId() == null ? null : goodsMapper.selectById(oi.getGoodsId());
            if (g != null) {
                g.setStock(BizUtil.nvl(g.getStock(), 0) + BizUtil.nvl(oi.getQuantity(), 0));
                goodsMapper.updateById(g);
            }
        }
    }

    private void requireSeller(ShopOrder order) {
        long uid = BizUtil.requireLogin();
        if (!BizUtil.isAdmin() && !BizUtil.eq(order.getSellerId(), uid)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只能操作自己店铺的订单");
        }
    }

    private ShopOrder requireOrder(Long id) {
        ShopOrder order = id == null ? null : orderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "订单不存在");
        }
        return order;
    }

    private List<Map<String, Object>> itemViews(Long orderId) {
        List<Map<String, Object>> rows = new ArrayList<>();
        for (OrderItem oi : BizUtil.filter(orderItemMapper.selectAll(),
                x -> BizUtil.eq(x.getOrderId(), orderId))) {
            rows.add(BizUtil.m("itemId", oi.getItemId(), "goodsId", oi.getGoodsId(),
                    "goodsName", oi.getGoodsName(), "price", oi.getPrice(),
                    "quantity", oi.getQuantity(), "subtotal", oi.getSubtotal()));
        }
        return rows;
    }

    private Map<String, Object> cartView(Cart c) {
        return BizUtil.m("cartId", c.getCartId(), "goodsId", c.getGoodsId(),
                "quantity", c.getQuantity(), "createTime", BizUtil.ts(c.getCreateTime()));
    }

    private Map<String, Object> orderView(ShopOrder o) {
        int status = BizUtil.nvl(o.getStatus(), 0);
        SysUser buyer = userMapper.selectById(o.getBuyerId());
        SysUser seller = userMapper.selectById(o.getSellerId());
        return BizUtil.m("orderId", o.getOrderId(), "orderNo", o.getOrderNo(),
                "buyerId", o.getBuyerId(),
                "buyerName", buyer == null ? "平台用户" : BizUtil.nvl(buyer.getRealName(), buyer.getUsername()),
                "sellerId", o.getSellerId(),
                "sellerName", seller == null ? "平台农户" : BizUtil.nvl(seller.getRealName(), seller.getUsername()),
                "totalAmount", o.getTotalAmount(), "payAmount", o.getPayAmount(),
                "address", o.getAddress(), "status", status,
                "statusText", status >= 0 && status < STATUS_TEXT.length ? STATUS_TEXT[status] : "未知状态",
                "payTime", BizUtil.ts(o.getPayTime()), "acceptTime", BizUtil.ts(o.getAcceptTime()),
                "shipTime", BizUtil.ts(o.getShipTime()), "finishTime", BizUtil.ts(o.getFinishTime()),
                "logisticsCompany", o.getLogisticsCompany(), "trackingNo", o.getTrackingNo(),
                "createTime", BizUtil.ts(o.getCreateTime()));
    }
}
