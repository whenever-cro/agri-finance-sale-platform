package com.rongxiaotong.entity;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/** 专家表（expert）—— 字段与《数据库设计说明书》表 4-18 一一对应。 */
@Data
public class Expert implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 专家ID */
    private Long expertId;

    /** 关联登录账号，可为空 */
    private Long userId;

    /** 专家姓名 */
    private String name;

    /** 擅长领域 */
    private String field;

    /** 职称 */
    private String title;

    /** 个人简介 */
    private String intro;

    /** 评分（0~5） */
    private BigDecimal rating;

    /** 累计解答数 */
    private Integer answeredCount;

    /** 头像 URL */
    private String avatar;

    /** 状态：0停用 1正常 */
    private Integer status;
}
