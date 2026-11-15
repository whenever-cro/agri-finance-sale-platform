package com.rongxiaotong.entity;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 联合组表（match_group）—— 字段与《数据库设计说明书》表 4-4 一一对应。 */
@Data
public class MatchGroup implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 联合组ID */
    private Long groupId;

    /** 联合组名称 */
    private String groupName;

    /** 所属区域 */
    private String region;

    /** 组合申请目标额度（元） */
    private BigDecimal targetAmount;

    /** 组合授信额度（元） */
    private BigDecimal totalLimit;

    /** 成员数量 */
    private Integer memberCount;

    /** 状态：0组建中 1已确认 2已解散 */
    private Integer status;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
