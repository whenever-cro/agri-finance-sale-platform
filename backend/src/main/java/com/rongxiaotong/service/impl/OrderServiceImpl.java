package com.rongxiaotong.service.impl;

import com.rongxiaotong.common.BusinessException;
import com.rongxiaotong.common.ResultCode;
import com.rongxiaotong.mapper.OrderMapper;
import com.rongxiaotong.service.OrderService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;
import com.rongxiaotong.dto.OrderCreateDTO;

/** Order服务 默认骨架实现：业务方法标记 TODO，待逐模块补全。 */
@Service
public class OrderServiceImpl implements OrderService {

    @Resource
    private OrderMapper orderMapper;

    @Override
    public Object cart(Map<String, Object> body) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 OrderMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【加入购物车接口】待实现");
    }

    @Override
    public Object orders(OrderCreateDTO body) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 OrderMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【创建订单接口】待实现");
    }

    @Override
    public Object pay(Long id, Map<String, Object> body) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 OrderMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【模拟支付接口】待实现");
    }

    @Override
    public Object listOrders(Map<String, Object> query) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 OrderMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【订单查询接口】待实现");
    }

    @Override
    public Object updateOrdersCancel(Long id, Map<String, Object> body) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 OrderMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【订单取消接口】待实现");
    }

    @Override
    public Object updateOrdersAccept(Long id, Map<String, Object> body) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 OrderMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【接单/拒单接口】待实现");
    }

    @Override
    public Object updateOrdersShip(Long id, Map<String, Object> body) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 OrderMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【发货录入接口】待实现");
    }

    @Override
    public Object updateOrdersConfirm(Long id, Map<String, Object> body) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 OrderMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【确认收货接口】待实现");
    }

    @Override
    public Object listOrdersStats(Map<String, Object> query) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 OrderMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【订单统计接口】待实现");
    }
}
