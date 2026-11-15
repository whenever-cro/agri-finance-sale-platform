package com.rongxiaotong.entity;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 采购需求响应表（purchase_response）—— 字段与《数据库设计说明书》表 4-14 一一对应。 */
@Data
public class PurchaseResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 响应ID */
    private Long responseId;

    /** 对应采购需求 */
    private Long demandId;

    /** 响应农户 */
    private Long farmerId;

    /** 关联商品 */
    private Long goodsId;

    /** 报价（元） */
    private BigDecimal price;

    /** 可供数量 */
    private BigDecimal quantity;

    /** 响应说明 */
    private String note;

    /** 状态：0待选择 1已采纳 2未采纳 */
    private Integer status;

    /** 响应时间 */
    private LocalDateTime createTime;
}
