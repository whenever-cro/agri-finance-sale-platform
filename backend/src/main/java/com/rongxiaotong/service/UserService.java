package com.rongxiaotong.service;

import java.util.Map;

/** User服务 —— 业务逻辑层，方法由《概要设计说明书》3.3 接口清单生成。 */
public interface UserService {

    /** 个人信息查看接口 —— GET /api/user/profile */
    Object listUserProfile(Map<String, Object> query);

    /** 个人信息修改接口 —— PUT /api/user/profile */
    Object updateUserProfile(Map<String, Object> body);

    /** 实名认证提交接口 —— POST /api/user/verify */
    Object verify(Map<String, Object> body);

    /** 密码修改接口 —— PUT /api/user/password */
    Object updateUserPassword(Map<String, Object> body);
}
