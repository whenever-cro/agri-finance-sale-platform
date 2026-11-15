package com.rongxiaotong.service;

import java.util.Map;
import com.rongxiaotong.dto.LoginDTO;
import com.rongxiaotong.dto.RegisterDTO;

/** Auth服务 —— 业务逻辑层，方法由《概要设计说明书》3.3 接口清单生成。 */
public interface AuthService {

    /** 用户注册接口 —— POST /api/auth/register */
    Object register(RegisterDTO body);

    /** 用户登录接口 —— POST /api/auth/login */
    Object login(LoginDTO body);

    /** 用户登出接口 —— POST /api/auth/logout */
    Object logout(Map<String, Object> body);

    /** 令牌刷新接口 —— POST /api/auth/refresh */
    Object refresh(Map<String, Object> body);
}
