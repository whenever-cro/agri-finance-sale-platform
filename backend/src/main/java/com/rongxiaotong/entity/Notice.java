package com.rongxiaotong.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/** 公告表（notice）—— 字段与《数据库设计说明书》表 4-20 一一对应。 */
@Data
public class Notice implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 公告ID */
    private Long noticeId;

    /** 发布管理员 */
    private Long adminId;

    /** 公告标题 */
    private String title;

    /** 公告正文 */
    private String content;

    /** 状态：0草稿 1已发布 2已下线 */
    private Integer status;

    /** 发布时间 */
    private LocalDateTime publishTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
