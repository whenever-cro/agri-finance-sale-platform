package com.rongxiaotong.enums;

/** 公告状态 —— 取值来自《数据库设计说明书》notice.status。 */
public enum NoticeStatus {

    DRAFT(0, "草稿"),
    PUBLISHED(1, "已发布"),
    OFFLINE(2, "已下线");

    private final int code;
    private final String label;

    NoticeStatus(int code, String label) { this.code = code; this.label = label; }

    public int getCode() { return code; }
    public String getLabel() { return label; }

    public static NoticeStatus of(Integer code) {
        if (code == null) return null;
        for (NoticeStatus v : values()) if (v.code == code) return v;
        return null;
    }
}
