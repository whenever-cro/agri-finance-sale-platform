package com.rongxiaotong.enums;

/** 预约状态 —— 取值来自《数据库设计说明书》appointment.status。 */
public enum AppointmentStatus {

    PENDING_CONFIRM(0, "待确认"),
    CONFIRMED(1, "已确认"),
    REJECTED(2, "已拒绝"),
    COMPLETED(3, "已完成"),
    CANCELLED(4, "已取消");

    private final int code;
    private final String label;

    AppointmentStatus(int code, String label) { this.code = code; this.label = label; }

    public int getCode() { return code; }
    public String getLabel() { return label; }

    public static AppointmentStatus of(Integer code) {
        if (code == null) return null;
        for (AppointmentStatus v : values()) if (v.code == code) return v;
        return null;
    }
}
