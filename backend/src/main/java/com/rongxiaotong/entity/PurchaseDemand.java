package com.rongxiaotong.entity;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;

/** 采购需求表（purchase_demand）—— 字段与《数据库设计说明书》表 4-13 一一对应。 */
@Data
public class PurchaseDemand implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 采购需求ID */
    private Long demandId;

    /** 发布方（合作方） */
    private Long buyerId;

    /** 采购品类 */
    private String category;

    /** 采购数量 */
    private BigDecimal quantity;

    /** 计量单位 */
    private String unit;

    /** 意向单价（元） */
    private BigDecimal price;

    /** 期望产地 */
    private String region;

    /** 报价截止日期 */
    private LocalDate deadline;

    /** 需求说明 */
    private String description;

    /** 状态：0进行中 1已匹配 2已关闭 */
    private Integer status;

    /** 发布时间 */
    private LocalDateTime createTime;
}
