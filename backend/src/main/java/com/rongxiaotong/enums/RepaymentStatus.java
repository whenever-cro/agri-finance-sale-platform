package com.rongxiaotong.enums;

/** 还款状态 —— 取值来自《数据库设计说明书》repayment_plan.repay_status。 */
public enum RepaymentStatus {

    UNPAID(0, "未还"),
    PAID(1, "已还"),
    OVERDUE(2, "逾期");

    private final int code;
    private final String label;

    RepaymentStatus(int code, String label) { this.code = code; this.label = label; }

    public int getCode() { return code; }
    public String getLabel() { return label; }

    public static RepaymentStatus of(Integer code) {
        if (code == null) return null;
        for (RepaymentStatus v : values()) if (v.code == code) return v;
        return null;
    }
}
