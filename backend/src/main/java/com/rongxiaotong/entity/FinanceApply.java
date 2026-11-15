package com.rongxiaotong.entity;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 融资申请表（finance_apply）—— 字段与《数据库设计说明书》表 4-2 一一对应。 */
@Data
public class FinanceApply implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 融资申请ID */
    private Long applyId;

    /** 申请农户 */
    private Long farmerId;

    /** 申请金额（元） */
    private BigDecimal amount;

    /** 融资用途 */
    private String purpose;

    /** 融资期限（月） */
    private Integer term;

    /** 还款来源说明 */
    private String repaySource;

    /** 所属联合组 */
    private Long groupId;

    /** 信用评分（0~100） */
    private BigDecimal creditScore;

    /** 授信额度（元） */
    private BigDecimal creditLimit;

    /** 状态：0待评估 1待匹配 2待审核 3通过 4驳回 5已放款 6已撤回 7已结清 */
    private Integer status;

    /** 提交时间 */
    private LocalDateTime submitTime;

    /** 状态更新时间 */
    private LocalDateTime updateTime;
}
