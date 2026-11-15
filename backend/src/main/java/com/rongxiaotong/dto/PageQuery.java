package com.rongxiaotong.dto;

import lombok.Data;

import java.io.Serializable;

/** PageQuery —— 对应《详细设计报告》输入项设计，字段可按需要继续补充校验注解。 */
@Data
public class PageQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 页码，默认 1 */
    private Integer page;

    /** 每页条数，默认 10 */
    private Integer size;

}
