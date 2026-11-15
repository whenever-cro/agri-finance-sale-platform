package com.rongxiaotong.dto;

import lombok.Data;

import java.io.Serializable;

/** QuestionDTO —— 对应《详细设计报告》输入项设计，字段可按需要继续补充校验注解。 */
@Data
public class QuestionDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 问题标题 */
    private String title;

    /** 问题内容 */
    private String content;

    /** 附图地址 */
    private String imageUrl;

    /** 指定专家ID */
    private Long expertId;

}
