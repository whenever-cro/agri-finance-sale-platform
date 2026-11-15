package com.rongxiaotong.entity;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 订单表（shop_order）—— 字段与《数据库设计说明书》表 4-11 一一对应。 */
@Data
public class ShopOrder implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 订单ID */
    private Long orderId;

    /** 业务订单号 */
    private String orderNo;

    /** 买家 */
    private Long buyerId;

    /** 卖家农户 */
    private Long sellerId;

    /** 订单总金额（元） */
    private BigDecimal totalAmount;

    /** 实付金额（元） */
    private BigDecimal payAmount;

    /** 收货地址 */
    private String address;

    /** 状态：0待付款 1待接单 2已接单 3已发货 4已完成 5已取消 6已拒单 */
    private Integer status;

    /** 支付时间 */
    private LocalDateTime payTime;

    /** 接单时间 */
    private LocalDateTime acceptTime;

    /** 发货时间 */
    private LocalDateTime shipTime;

    /** 完成时间 */
    private LocalDateTime finishTime;

    /** 物流公司 */
    private String logisticsCompany;

    /** 运单号 */
    private String trackingNo;

    /** 下单时间 */
    private LocalDateTime createTime;
}
