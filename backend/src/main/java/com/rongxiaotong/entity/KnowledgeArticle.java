package com.rongxiaotong.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/** 知识文章表（knowledge_article）—— 字段与《数据库设计说明书》表 4-15 一一对应。 */
@Data
public class KnowledgeArticle implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 文章ID */
    private Long articleId;

    /** 作者 */
    private Long authorId;

    /** 文章标题 */
    private String title;

    /** 分类（作物/技术） */
    private String category;

    /** 正文内容 */
    private String content;

    /** 阅读量 */
    private Integer viewCount;

    /** 状态：0草稿 1已发布 2已下架 */
    private Integer status;

    /** 发布时间 */
    private LocalDateTime publishTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
