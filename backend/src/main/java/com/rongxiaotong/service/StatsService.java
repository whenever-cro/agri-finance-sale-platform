package com.rongxiaotong.service;

import java.util.Map;

/** Stats服务 —— 业务逻辑层，方法由《概要设计说明书》3.3 接口清单生成。 */
public interface StatsService {

    /** 平台运营数据概览 */
    Object overview(Map<String, Object> query);

    /** 销售数据统计 */
    Object salesStats(Map<String, Object> query);
}
