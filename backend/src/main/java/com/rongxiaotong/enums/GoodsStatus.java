package com.rongxiaotong.enums;

/** 商品状态 —— 取值来自《数据库设计说明书》goods.status。 */
public enum GoodsStatus {

    OFF_SHELF(0, "下架"),
    ON_SHELF(1, "上架"),
    VIOLATION_OFFLINE(2, "违规下架");

    private final int code;
    private final String label;

    GoodsStatus(int code, String label) { this.code = code; this.label = label; }

    public int getCode() { return code; }
    public String getLabel() { return label; }

    public static GoodsStatus of(Integer code) {
        if (code == null) return null;
        for (GoodsStatus v : values()) if (v.code == code) return v;
        return null;
    }
}
