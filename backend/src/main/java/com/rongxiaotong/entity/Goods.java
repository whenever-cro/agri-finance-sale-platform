package com.rongxiaotong.entity;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 商品表（goods）—— 字段与《数据库设计说明书》表 4-9 一一对应。 */
@Data
public class Goods implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 商品ID */
    private Long goodsId;

    /** 发布农户 */
    private Long sellerId;

    /** 商品名称 */
    private String name;

    /** 商品品类 */
    private String category;

    /** 销售单价（元） */
    private BigDecimal price;

    /** 计量单位 */
    private String unit;

    /** 库存数量 */
    private Integer stock;

    /** 封面图片 URL */
    private String coverUrl;

    /** 商品描述 */
    private String description;

    /** 产地 */
    private String region;

    /** 状态：0下架 1上架 2违规下架 */
    private Integer status;

    /** 累计销量 */
    private Integer sales;

    /** 发布时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
