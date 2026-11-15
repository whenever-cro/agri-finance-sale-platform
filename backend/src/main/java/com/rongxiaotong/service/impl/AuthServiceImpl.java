package com.rongxiaotong.service.impl;

import com.rongxiaotong.common.BusinessException;
import com.rongxiaotong.common.ResultCode;
import com.rongxiaotong.mapper.UserMapper;
import com.rongxiaotong.service.AuthService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;
import com.rongxiaotong.dto.LoginDTO;
import com.rongxiaotong.dto.RegisterDTO;

/** Auth服务 默认骨架实现：业务方法标记 TODO，待逐模块补全。 */
@Service
public class AuthServiceImpl implements AuthService {

    @Resource
    private UserMapper userMapper;

    @Override
    public Object register(RegisterDTO body) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 UserMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【用户注册接口】待实现");
    }

    @Override
    public Object login(LoginDTO body) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 UserMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【用户登录接口】待实现");
    }

    @Override
    public Object logout(Map<String, Object> body) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 UserMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【用户登出接口】待实现");
    }

    @Override
    public Object refresh(Map<String, Object> body) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 UserMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【令牌刷新接口】待实现");
    }
}
