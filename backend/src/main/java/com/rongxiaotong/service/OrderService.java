package com.rongxiaotong.service;

import java.util.Map;
import com.rongxiaotong.dto.OrderCreateDTO;

/** Order服务 —— 业务逻辑层，方法由《概要设计说明书》3.3 接口清单生成。 */
public interface OrderService {

    /** 加入购物车接口 —— POST /api/cart */
    Object cart(Map<String, Object> body);

    /** 购物车列表 —— GET /api/cart（页面展示所需） */
    Object listCart(Map<String, Object> query);

    /** 删除购物车条目 —— DELETE /api/cart/{id}（页面操作所需） */
    Object deleteCart(Long id, Map<String, Object> body);

    /** 修改购物车数量 —— PUT /api/cart/{id}（页面操作所需） */
    Object updateCart(Long id, Map<String, Object> body);

    /** 创建订单接口 —— POST /api/orders */
    Object orders(OrderCreateDTO body);

    /** 模拟支付接口 —— POST /api/orders/{id}/pay */
    Object pay(Long id, Map<String, Object> body);

    /** 订单查询接口 —— GET /api/orders */
    Object listOrders(Map<String, Object> query);

    /** 订单取消接口 —— PUT /api/orders/{id}/cancel */
    Object updateOrdersCancel(Long id, Map<String, Object> body);

    /** 接单/拒单接口 —— PUT /api/orders/{id}/accept */
    Object updateOrdersAccept(Long id, Map<String, Object> body);

    /** 发货录入接口 —— PUT /api/orders/{id}/ship */
    Object updateOrdersShip(Long id, Map<String, Object> body);

    /** 确认收货接口 —— PUT /api/orders/{id}/confirm */
    Object updateOrdersConfirm(Long id, Map<String, Object> body);

    /** 订单统计接口 —— GET /api/orders/stats */
    Object listOrdersStats(Map<String, Object> query);
}
