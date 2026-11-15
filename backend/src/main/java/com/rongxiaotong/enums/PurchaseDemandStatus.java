package com.rongxiaotong.enums;

/** 采购需求状态 —— 取值来自《数据库设计说明书》purchase_demand.status。 */
public enum PurchaseDemandStatus {

    ONGOING(0, "进行中"),
    MATCHED(1, "已匹配"),
    CLOSED(2, "已关闭");

    private final int code;
    private final String label;

    PurchaseDemandStatus(int code, String label) { this.code = code; this.label = label; }

    public int getCode() { return code; }
    public String getLabel() { return label; }

    public static PurchaseDemandStatus of(Integer code) {
        if (code == null) return null;
        for (PurchaseDemandStatus v : values()) if (v.code == code) return v;
        return null;
    }
}
