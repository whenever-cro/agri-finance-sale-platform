package com.rongxiaotong.enums;

/** 账号状态 —— 取值来自《数据库设计说明书》sys_user.status。 */
public enum AccountStatus {

    DISABLED(0, "禁用"),
    NORMAL(1, "正常");

    private final int code;
    private final String label;

    AccountStatus(int code, String label) { this.code = code; this.label = label; }

    public int getCode() { return code; }
    public String getLabel() { return label; }

    public static AccountStatus of(Integer code) {
        if (code == null) return null;
        for (AccountStatus v : values()) if (v.code == code) return v;
        return null;
    }
}
