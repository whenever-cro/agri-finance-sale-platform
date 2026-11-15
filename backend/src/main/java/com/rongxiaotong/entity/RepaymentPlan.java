package com.rongxiaotong.entity;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;

/** 还款计划表（repayment_plan）—— 字段与《数据库设计说明书》表 4-8 一一对应。 */
@Data
public class RepaymentPlan implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 计划ID */
    private Long planId;

    /** 所属融资订单 */
    private Long loanId;

    /** 期数（从1开始） */
    private Integer periodNo;

    /** 应还日期 */
    private LocalDate dueDate;

    /** 应还本金（元） */
    private BigDecimal principal;

    /** 应还利息（元） */
    private BigDecimal interest;

    /** 应还合计（元） */
    private BigDecimal total;

    /** 还款状态：0未还 1已还 2逾期 */
    private Integer repayStatus;

    /** 实际还款时间 */
    private LocalDateTime repayTime;
}
