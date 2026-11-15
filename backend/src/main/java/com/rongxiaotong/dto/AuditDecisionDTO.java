package com.rongxiaotong.dto;

import lombok.Data;

import java.io.Serializable;

/** AuditDecisionDTO —— 对应《详细设计报告》输入项设计，字段可按需要继续补充校验注解。 */
@Data
public class AuditDecisionDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 融资申请ID */
    private Long applyId;

    /** 通过/驳回/补材料 */
    private String decision;

    /** 审核意见 */
    private String opinion;

    /** 授信额度 */
    private java.math.BigDecimal creditLimit;

}
