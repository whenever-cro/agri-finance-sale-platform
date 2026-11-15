package com.rongxiaotong.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/** 购物车表（cart）—— 字段与《数据库设计说明书》表 4-10 一一对应。 */
@Data
public class Cart implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 购物车条目ID */
    private Long cartId;

    /** 买家 */
    private Long buyerId;

    /** 商品 */
    private Long goodsId;

    /** 购买数量 */
    private Integer quantity;

    /** 加入时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
