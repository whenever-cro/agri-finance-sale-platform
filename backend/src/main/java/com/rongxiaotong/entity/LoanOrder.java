package com.rongxiaotong.entity;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 融资订单表（loan_order）—— 字段与《数据库设计说明书》表 4-7 一一对应。 */
@Data
public class LoanOrder implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 融资订单ID */
    private Long loanId;

    /** 对应融资申请 */
    private Long applyId;

    /** 放款投资方 */
    private Long investorId;

    /** 实际放款金额（元） */
    private BigDecimal loanAmount;

    /** 年化利率（%） */
    private BigDecimal interestRate;

    /** 期限（月） */
    private Integer term;

    /** 放款渠道说明 */
    private String disburseChannel;

    /** 放款时间 */
    private LocalDateTime disburseTime;

    /** 放款进度节点说明 */
    private String trackStatus;

    /** 状态：0待放款 1已放款 2还款中 3已结清 4逾期 */
    private Integer status;

    /** 创建时间 */
    private LocalDateTime createTime;
}
