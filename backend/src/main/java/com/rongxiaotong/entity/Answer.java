package com.rongxiaotong.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/** 回复表（answer）—— 字段与《数据库设计说明书》表 4-17 一一对应。 */
@Data
public class Answer implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 回复ID */
    private Long answerId;

    /** 所属问题 */
    private Long questionId;

    /** 回复人 */
    private Long responderId;

    /** 回复内容 */
    private String content;

    /** 上级回复ID，用于追问 */
    private Long parentId;

    /** 是否专家回复：0否 1是 */
    private Integer isExpert;

    /** 回复时间 */
    private LocalDateTime createTime;
}
