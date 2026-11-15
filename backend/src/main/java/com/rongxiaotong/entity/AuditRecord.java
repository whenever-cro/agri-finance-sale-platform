package com.rongxiaotong.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/** 审核记录表（audit_record）—— 字段与《数据库设计说明书》表 4-6 一一对应。 */
@Data
public class AuditRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 审核记录ID */
    private Long auditId;

    /** 被审核的融资申请 */
    private Long applyId;

    /** 审核人（投资方） */
    private Long auditorId;

    /** 审核结果：1通过 2驳回 3补材料 */
    private Integer result;

    /** 审核意见 */
    private String opinion;

    /** 审核时风控数据快照（JSON） */
    private String riskSnapshot;

    /** 审核时间 */
    private LocalDateTime auditTime;
}
