package com.rongxiaotong.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/** 问答表（question）—— 字段与《数据库设计说明书》表 4-16 一一对应。 */
@Data
public class Question implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 问题ID */
    private Long questionId;

    /** 提问人 */
    private Long askerId;

    /** 问题标题 */
    private String title;

    /** 问题描述 */
    private String content;

    /** 附图地址，多张以逗号分隔 */
    private String images;

    /** 指派专家 */
    private Long expertId;

    /** 状态：0待回答 1已回答 2已解决 */
    private Integer status;

    /** 回复数量 */
    private Integer answerCount;

    /** 提问时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
