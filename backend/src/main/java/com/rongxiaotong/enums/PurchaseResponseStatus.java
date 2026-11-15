package com.rongxiaotong.enums;

/** 采购响应状态 —— 取值来自《数据库设计说明书》purchase_response.status。 */
public enum PurchaseResponseStatus {

    PENDING(0, "待选择"),
    ACCEPTED(1, "已采纳"),
    REJECTED(2, "未采纳");

    private final int code;
    private final String label;

    PurchaseResponseStatus(int code, String label) { this.code = code; this.label = label; }

    public int getCode() { return code; }
    public String getLabel() { return label; }

    public static PurchaseResponseStatus of(Integer code) {
        if (code == null) return null;
        for (PurchaseResponseStatus v : values()) if (v.code == code) return v;
        return null;
    }
}
