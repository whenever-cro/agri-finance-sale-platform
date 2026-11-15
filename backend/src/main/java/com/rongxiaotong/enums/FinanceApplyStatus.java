package com.rongxiaotong.enums;

/** 融资申请状态 —— 取值来自《数据库设计说明书》finance_apply.status。 */
public enum FinanceApplyStatus {

    PENDING_EVALUATION(0, "待评估"),
    PENDING_MATCH(1, "待匹配"),
    PENDING_AUDIT(2, "待审核"),
    APPROVED(3, "通过"),
    REJECTED(4, "驳回"),
    DISBURSED(5, "已放款"),
    WITHDRAWN(6, "已撤回"),
    SETTLED(7, "已结清");

    private final int code;
    private final String label;

    FinanceApplyStatus(int code, String label) { this.code = code; this.label = label; }

    public int getCode() { return code; }
    public String getLabel() { return label; }

    public static FinanceApplyStatus of(Integer code) {
        if (code == null) return null;
        for (FinanceApplyStatus v : values()) if (v.code == code) return v;
        return null;
    }
}
