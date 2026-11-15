package com.rongxiaotong.enums;

/** 问答状态 —— 取值来自《数据库设计说明书》question.status。 */
public enum QuestionStatus {

    PENDING(0, "待回答"),
    ANSWERED(1, "已回答"),
    RESOLVED(2, "已解决");

    private final int code;
    private final String label;

    QuestionStatus(int code, String label) { this.code = code; this.label = label; }

    public int getCode() { return code; }
    public String getLabel() { return label; }

    public static QuestionStatus of(Integer code) {
        if (code == null) return null;
        for (QuestionStatus v : values()) if (v.code == code) return v;
        return null;
    }
}
