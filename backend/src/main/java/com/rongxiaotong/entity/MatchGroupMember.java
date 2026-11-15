package com.rongxiaotong.entity;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 联合组成员表（match_group_member）—— 字段与《数据库设计说明书》表 4-5 一一对应。 */
@Data
public class MatchGroupMember implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 成员记录ID */
    private Long memberId;

    /** 所属联合组 */
    private Long groupId;

    /** 成员农户 */
    private Long farmerId;

    /** 关联融资申请 */
    private Long applyId;

    /** 成员个人授信额度（元） */
    private BigDecimal memberLimit;

    /** 确认状态：0待确认 1已确认 2拒绝 */
    private Integer confirmStatus;

    /** 入组确认时间 */
    private LocalDateTime joinTime;
}
