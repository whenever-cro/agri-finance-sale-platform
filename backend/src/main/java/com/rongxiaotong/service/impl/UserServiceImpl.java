package com.rongxiaotong.service.impl;

import com.rongxiaotong.common.BusinessException;
import com.rongxiaotong.common.ResultCode;
import com.rongxiaotong.mapper.UserMapper;
import com.rongxiaotong.service.UserService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

/** User服务 默认骨架实现：业务方法标记 TODO，待逐模块补全。 */
@Service
public class UserServiceImpl implements UserService {

    @Resource
    private UserMapper userMapper;

    @Override
    public Object listUserProfile(Map<String, Object> query) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 UserMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【个人信息查看接口】待实现");
    }

    @Override
    public Object updateUserProfile(Map<String, Object> body) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 UserMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【个人信息修改接口】待实现");
    }

    @Override
    public Object verify(Map<String, Object> body) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 UserMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【实名认证提交接口】待实现");
    }

    @Override
    public Object updateUserPassword(Map<String, Object> body) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 UserMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【密码修改接口】待实现");
    }
}
