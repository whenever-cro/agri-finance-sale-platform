package com.rongxiaotong.service.impl;

import com.rongxiaotong.common.BusinessException;
import com.rongxiaotong.common.ResultCode;
import com.rongxiaotong.mapper.OrderMapper;
import com.rongxiaotong.service.StatsService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

/** Stats服务 默认骨架实现：业务方法标记 TODO，待逐模块补全。 */
@Service
public class StatsServiceImpl implements StatsService {

    @Resource
    private OrderMapper orderMapper;

    @Override
    public Object overview(Map<String, Object> query) {
        // TODO 平台运营数据概览
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【平台运营数据概览】待实现");
    }

    @Override
    public Object salesStats(Map<String, Object> query) {
        // TODO 销售数据统计
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【销售数据统计】待实现");
    }
}
