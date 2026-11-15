package com.rongxiaotong.enums;

/** 专家状态 —— 取值来自《数据库设计说明书》expert.status。 */
public enum ExpertStatus {

    DISABLED(0, "停用"),
    NORMAL(1, "正常");

    private final int code;
    private final String label;

    ExpertStatus(int code, String label) { this.code = code; this.label = label; }

    public int getCode() { return code; }
    public String getLabel() { return label; }

    public static ExpertStatus of(Integer code) {
        if (code == null) return null;
        for (ExpertStatus v : values()) if (v.code == code) return v;
        return null;
    }
}
