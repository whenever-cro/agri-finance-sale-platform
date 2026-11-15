package com.rongxiaotong.entity;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/** 订单明细表（order_item）—— 字段与《数据库设计说明书》表 4-12 一一对应。 */
@Data
public class OrderItem implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 明细ID */
    private Long itemId;

    /** 所属订单 */
    private Long orderId;

    /** 商品 */
    private Long goodsId;

    /** 商品名称快照 */
    private String goodsName;

    /** 成交单价快照（元） */
    private BigDecimal price;

    /** 购买数量 */
    private Integer quantity;

    /** 小计金额（元） */
    private BigDecimal subtotal;
}
