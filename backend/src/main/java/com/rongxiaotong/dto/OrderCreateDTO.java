package com.rongxiaotong.dto;

import lombok.Data;

import java.io.Serializable;

/** OrderCreateDTO —— 对应《详细设计报告》输入项设计，字段可按需要继续补充校验注解。 */
@Data
public class OrderCreateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 商品ID */
    private Long goodsId;

    /** 购买数量 */
    private Integer quantity;

    /** 收货地址ID（预留） */
    private Long addressId;

    /** 收货地址文本（前端下单时直接传入） */
    private String address;

}
