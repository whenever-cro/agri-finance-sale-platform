package com.rongxiaotong.enums;

/** 联合组状态 —— 取值来自《数据库设计说明书》match_group.status。 */
public enum MatchGroupStatus {

    FORMING(0, "组建中"),
    CONFIRMED(1, "已确认"),
    DISSOLVED(2, "已解散");

    private final int code;
    private final String label;

    MatchGroupStatus(int code, String label) { this.code = code; this.label = label; }

    public int getCode() { return code; }
    public String getLabel() { return label; }

    public static MatchGroupStatus of(Integer code) {
        if (code == null) return null;
        for (MatchGroupStatus v : values()) if (v.code == code) return v;
        return null;
    }
}
