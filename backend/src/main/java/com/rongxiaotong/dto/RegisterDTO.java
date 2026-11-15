package com.rongxiaotong.dto;

import lombok.Data;

import java.io.Serializable;

/** RegisterDTO —— 对应《详细设计报告》输入项设计，字段可按需要继续补充校验注解。 */
@Data
public class RegisterDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 登录账号 */
    private String username;

    /** 密码 */
    private String password;

    /** 角色 1农户 2投资方 3合作方 */
    private Integer role;

    /** 姓名 */
    private String realName;

    /** 手机号 */
    private String phone;

}
