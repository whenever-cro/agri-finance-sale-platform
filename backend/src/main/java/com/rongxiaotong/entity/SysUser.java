package com.rongxiaotong.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/** 用户表（sys_user）—— 字段与《数据库设计说明书》表 4-1 一一对应。 */
@Data
public class SysUser implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户ID，主键 */
    private Long userId;

    /** 登录账号 */
    private String username;

    /** BCrypt 加盐哈希后的密码 */
    private String password;

    /** 角色：1农户 2投资方 3合作方 9管理员 */
    private Integer role;

    /** 真实姓名 */
    private String realName;

    /** 手机号 */
    private String phone;

    /** 身份证号（脱敏存储） */
    private String idCard;

    /** 所属区域，融资联合组匹配依据 */
    private String region;

    /** 经营规模等级：1小 2中 3大 */
    private Integer scaleLevel;

    /** 实名认证：0未认证 1待审核 2已认证 3驳回 */
    private Integer verifyStatus;

    /** 账号状态：0禁用 1正常 */
    private Integer status;

    /** 头像图片 URL */
    private String avatar;

    /** 注册时间 */
    private LocalDateTime createdAt;

    /** 最后更新时间 */
    private LocalDateTime updatedAt;
}
