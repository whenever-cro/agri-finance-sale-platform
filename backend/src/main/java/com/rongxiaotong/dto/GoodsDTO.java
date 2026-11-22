package com.rongxiaotong.dto;

import lombok.Data;

import java.io.Serializable;

/** GoodsDTO —— 商品发布输入项（补充计量单位与产地，对应 goods 表字段）。 */
@Data
public class GoodsDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 商品名称 */
    private String name;

    /** 品类 */
    private String category;

    /** 单价 */
    private java.math.BigDecimal price;

    /** 库存 */
    private Integer stock;

    /** 图片地址 */
    private String imageUrl;

    /** 商品描述 */
    private String description;

    /** 计量单位 */
    private String unit;

    /** 产地 */
    private String region;

}
