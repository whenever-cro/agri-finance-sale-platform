package com.rongxiaotong.dto;

import lombok.Data;

import java.io.Serializable;

/** AppointmentDTO —— 对应《详细设计报告》输入项设计，字段可按需要继续补充校验注解。 */
@Data
public class AppointmentDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 专家ID */
    private Long expertId;

    /** 预约时间 */
    private java.time.LocalDateTime appointTime;

    /** 咨询内容 */
    private String description;

}
