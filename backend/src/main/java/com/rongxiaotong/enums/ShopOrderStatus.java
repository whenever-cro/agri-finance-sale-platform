package com.rongxiaotong.enums;

/** 交易订单状态 —— 取值来自《数据库设计说明书》shop_order.status。 */
public enum ShopOrderStatus {

    PENDING_PAYMENT(0, "待付款"),
    PENDING_ACCEPT(1, "待接单"),
    ACCEPTED(2, "已接单"),
    SHIPPED(3, "已发货"),
    COMPLETED(4, "已完成"),
    CANCELLED(5, "已取消"),
    REJECTED(6, "已拒单");

    private final int code;
    private final String label;

    ShopOrderStatus(int code, String label) { this.code = code; this.label = label; }

    public int getCode() { return code; }
    public String getLabel() { return label; }

    public static ShopOrderStatus of(Integer code) {
        if (code == null) return null;
        for (ShopOrderStatus v : values()) if (v.code == code) return v;
        return null;
    }
}
