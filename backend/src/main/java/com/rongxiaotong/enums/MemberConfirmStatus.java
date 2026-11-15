package com.rongxiaotong.enums;

/** 入组确认状态 —— 取值来自《数据库设计说明书》match_group_member.confirm_status。 */
public enum MemberConfirmStatus {

    PENDING(0, "待确认"),
    CONFIRMED(1, "已确认"),
    REJECTED(2, "拒绝");

    private final int code;
    private final String label;

    MemberConfirmStatus(int code, String label) { this.code = code; this.label = label; }

    public int getCode() { return code; }
    public String getLabel() { return label; }

    public static MemberConfirmStatus of(Integer code) {
        if (code == null) return null;
        for (MemberConfirmStatus v : values()) if (v.code == code) return v;
        return null;
    }
}
