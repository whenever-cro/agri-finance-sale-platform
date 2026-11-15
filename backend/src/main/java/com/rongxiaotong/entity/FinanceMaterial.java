package com.rongxiaotong.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/** 融资申请资料表（finance_material）—— 字段与《数据库设计说明书》表 4-3 一一对应。 */
@Data
public class FinanceMaterial implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 资料ID */
    private Long materialId;

    /** 所属融资申请 */
    private Long applyId;

    /** 资料类型：1身份证 2经营证明 3土地合同 4银行流水 5其他 */
    private Integer type;

    /** 原始文件名 */
    private String fileName;

    /** OBS 访问地址 */
    private String fileUrl;

    /** 上传时间 */
    private LocalDateTime uploadTime;
}
