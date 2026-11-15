package com.rongxiaotong.service.impl;

import com.rongxiaotong.common.BusinessException;
import com.rongxiaotong.common.ResultCode;
import com.rongxiaotong.mapper.UserMapper;
import com.rongxiaotong.service.AdminService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

/** Admin服务 默认骨架实现：业务方法标记 TODO，待逐模块补全。 */
@Service
public class AdminServiceImpl implements AdminService {

    @Resource
    private UserMapper userMapper;

    @Override
    public Object listAdminUsers(Map<String, Object> query) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 UserMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【用户管理接口】待实现");
    }

    @Override
    public Object updateUsersStatus(Long id, Map<String, Object> body) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 UserMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【用户管理接口】待实现");
    }

    @Override
    public Object listAdminGoods(Map<String, Object> query) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 UserMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【商品管理接口】待实现");
    }

    @Override
    public Object updateGoodsTakedown(Long id, Map<String, Object> body) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 UserMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【商品管理接口】待实现");
    }

    @Override
    public Object listAdminFinance(Map<String, Object> query) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 UserMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【融资订单监控接口】待实现");
    }

    @Override
    public Object listAdminPartners(Map<String, Object> query) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 UserMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【合作方审核接口】待实现");
    }

    @Override
    public Object updatePartnersAudit(Long id, Map<String, Object> body) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 UserMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【合作方审核接口】待实现");
    }

    @Override
    public Object listAdminStats(Map<String, Object> query) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 UserMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【数据统计接口】待实现");
    }
}
