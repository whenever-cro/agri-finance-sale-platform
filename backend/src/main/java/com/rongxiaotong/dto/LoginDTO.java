package com.rongxiaotong.dto;

import lombok.Data;

import java.io.Serializable;

/** LoginDTO —— 对应《详细设计报告》输入项设计，字段可按需要继续补充校验注解。 */
@Data
public class LoginDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 登录账号 */
    private String username;

    /** 密码 */
    private String password;

}
