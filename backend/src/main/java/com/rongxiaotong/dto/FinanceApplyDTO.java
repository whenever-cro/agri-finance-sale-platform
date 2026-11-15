package com.rongxiaotong.dto;

import lombok.Data;

import java.io.Serializable;

/** FinanceApplyDTO —— 对应《详细设计报告》输入项设计，字段可按需要继续补充校验注解。 */
@Data
public class FinanceApplyDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 申请金额（元） */
    private java.math.BigDecimal amount;

    /** 融资用途 */
    private String purpose;

    /** 期限（月） */
    private Integer term;

    /** 还款来源 */
    private String repaySource;

}
