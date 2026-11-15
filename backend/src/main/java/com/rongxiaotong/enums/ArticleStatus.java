package com.rongxiaotong.enums;

/** 知识文章状态 —— 取值来自《数据库设计说明书》knowledge_article.status。 */
public enum ArticleStatus {

    DRAFT(0, "草稿"),
    PUBLISHED(1, "已发布"),
    OFFLINE(2, "已下架");

    private final int code;
    private final String label;

    ArticleStatus(int code, String label) { this.code = code; this.label = label; }

    public int getCode() { return code; }
    public String getLabel() { return label; }

    public static ArticleStatus of(Integer code) {
        if (code == null) return null;
        for (ArticleStatus v : values()) if (v.code == code) return v;
        return null;
    }
}
