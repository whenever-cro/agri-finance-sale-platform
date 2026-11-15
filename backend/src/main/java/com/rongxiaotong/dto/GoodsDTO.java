package com.rongxiaotong.dto;

import lombok.Data;

import java.io.Serializable;

/** GoodsDTO —— 对应《详细设计报告》输入项设计，字段可按需要继续补充校验注解。 */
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

}
