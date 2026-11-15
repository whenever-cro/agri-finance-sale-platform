package com.rongxiaotong.enums;

/** 融资订单状态 —— 取值来自《数据库设计说明书》loan_order.status。 */
public enum LoanOrderStatus {

    PENDING_DISBURSE(0, "待放款"),
    DISBURSED(1, "已放款"),
    REPAYING(2, "还款中"),
    SETTLED(3, "已结清"),
    OVERDUE(4, "逾期");

    private final int code;
    private final String label;

    LoanOrderStatus(int code, String label) { this.code = code; this.label = label; }

    public int getCode() { return code; }
    public String getLabel() { return label; }

    public static LoanOrderStatus of(Integer code) {
        if (code == null) return null;
        for (LoanOrderStatus v : values()) if (v.code == code) return v;
        return null;
    }
}
