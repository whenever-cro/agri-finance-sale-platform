package com.rongxiaotong.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/** 预约表（appointment）—— 字段与《数据库设计说明书》表 4-19 一一对应。 */
@Data
public class Appointment implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 预约ID */
    private Long appointmentId;

    /** 预约农户 */
    private Long farmerId;

    /** 预约专家 */
    private Long expertId;

    /** 预约时间 */
    private LocalDateTime appointTime;

    /** 咨询事项 */
    private String topic;

    /** 状态：0待确认 1已确认 2已拒绝 3已完成 4已取消 */
    private Integer status;

    /** 提交时间 */
    private LocalDateTime createTime;
}
