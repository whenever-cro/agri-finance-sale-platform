package com.rongxiaotong.enums;

/** 实名认证状态 —— 取值来自《数据库设计说明书》sys_user.verify_status。 */
public enum VerifyStatus {

    NOT_VERIFIED(0, "未认证"),
    PENDING(1, "待审核"),
    VERIFIED(2, "已认证"),
    REJECTED(3, "驳回");

    private final int code;
    private final String label;

    VerifyStatus(int code, String label) { this.code = code; this.label = label; }

    public int getCode() { return code; }
    public String getLabel() { return label; }

    public static VerifyStatus of(Integer code) {
        if (code == null) return null;
        for (VerifyStatus v : values()) if (v.code == code) return v;
        return null;
    }
}
