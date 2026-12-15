package com.rongxiaotong.controller;

import com.rongxiaotong.common.Result;
import com.rongxiaotong.service.OrderService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;
import com.rongxiaotong.dto.OrderCreateDTO;

/** Order控制器 —— 由《概要设计说明书》2.3 分层组件汇总与 3.3 接口设计生成，共 9 个接口。 */
@RestController
public class OrderController {

    @Resource
    private OrderService orderService;

    /**
     * 加入购物车接口 —— POST /api/cart（对应《概要设计说明书》3.3 接口清单）
     */
    @PostMapping("/api/cart")
    public Result<Object> cart(@RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(orderService.cart(body));
    }

    /**
     * 购物车列表 —— GET /api/cart（页面展示所需）
     */
    @GetMapping("/api/cart")
    public Result<Object> listCart(@RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(orderService.listCart(query));
    }

    /**
     * 删除购物车条目 —— DELETE /api/cart/{id}
     */
    @DeleteMapping("/api/cart/{id}")
    public Result<Object> deleteCart(@PathVariable("id") Long id,
                                     @RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(orderService.deleteCart(id, body));
    }

    /**
     * 修改购物车数量 —— PUT /api/cart/{id}（参数 quantity）
     */
    @PutMapping("/api/cart/{id}")
    public Result<Object> updateCart(@PathVariable("id") Long id,
                                     @RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(orderService.updateCart(id, body));
    }

    /**
     * 创建订单接口 —— POST /api/orders（对应《概要设计说明书》3.3 接口清单）
     */
    @PostMapping("/api/orders")
    public Result<Object> orders(@RequestBody(required = false) OrderCreateDTO body) {
        return Result.ok(orderService.orders(body));
    }

    /**
     * 模拟支付接口 —— POST /api/orders/{id}/pay（对应《概要设计说明书》3.3 接口清单）
     */
    @PostMapping("/api/orders/{id}/pay")
    public Result<Object> pay(@PathVariable("id") Long id, @RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(orderService.pay(id, body));
    }

    /**
     * 订单查询接口 —— GET /api/orders（对应《概要设计说明书》3.3 接口清单）
     */
    @GetMapping("/api/orders")
    public Result<Object> listOrders(@RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(orderService.listOrders(query));
    }

    /**
     * 订单取消接口 —— PUT /api/orders/{id}/cancel（对应《概要设计说明书》3.3 接口清单）
     */
    @PutMapping("/api/orders/{id}/cancel")
    public Result<Object> updateOrdersCancel(@PathVariable("id") Long id, @RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(orderService.updateOrdersCancel(id, body));
    }

    /**
     * 接单/拒单接口 —— PUT /api/orders/{id}/accept（对应《概要设计说明书》3.3 接口清单）
     */
    @PutMapping("/api/orders/{id}/accept")
    public Result<Object> updateOrdersAccept(@PathVariable("id") Long id, @RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(orderService.updateOrdersAccept(id, body));
    }

    /**
     * 发货录入接口 —— PUT /api/orders/{id}/ship（对应《概要设计说明书》3.3 接口清单）
     */
    @PutMapping("/api/orders/{id}/ship")
    public Result<Object> updateOrdersShip(@PathVariable("id") Long id, @RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(orderService.updateOrdersShip(id, body));
    }

    /**
     * 确认收货接口 —— PUT /api/orders/{id}/confirm（对应《概要设计说明书》3.3 接口清单）
     */
    @PutMapping("/api/orders/{id}/confirm")
    public Result<Object> updateOrdersConfirm(@PathVariable("id") Long id, @RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(orderService.updateOrdersConfirm(id, body));
    }

    /**
     * 订单统计接口 —— GET /api/orders/stats（对应《概要设计说明书》3.3 接口清单）
     */
    @GetMapping("/api/orders/stats")
    public Result<Object> listOrdersStats(@RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(orderService.listOrdersStats(query));
    }
}
