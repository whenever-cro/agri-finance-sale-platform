package com.rongxiaotong.service.impl;

import com.rongxiaotong.common.BusinessException;
import com.rongxiaotong.common.ResultCode;
import com.rongxiaotong.mapper.ExpertMapper;
import com.rongxiaotong.service.ExpertService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

/** Expert服务 默认骨架实现：业务方法标记 TODO，待逐模块补全。 */
@Service
public class ExpertServiceImpl implements ExpertService {

    @Resource
    private ExpertMapper expertMapper;

    @Override
    public Object listExpert(Map<String, Object> query) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 ExpertMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【专家列表接口】待实现");
    }

    @Override
    public Object getExpert(Long id, Map<String, Object> query) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 ExpertMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【专家详情接口】待实现");
    }
}
