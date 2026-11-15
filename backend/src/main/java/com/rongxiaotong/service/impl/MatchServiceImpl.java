package com.rongxiaotong.service.impl;

import com.rongxiaotong.common.BusinessException;
import com.rongxiaotong.common.ResultCode;
import com.rongxiaotong.mapper.MatchGroupMapper;
import com.rongxiaotong.service.MatchService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

/** Match服务 默认骨架实现：业务方法标记 TODO，待逐模块补全。 */
@Service
public class MatchServiceImpl implements MatchService {

    @Resource
    private MatchGroupMapper matchGroupMapper;

    @Override
    public Object evaluate(Long applyid, Map<String, Object> body) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 MatchGroupMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【授信评估发起接口】待实现");
    }

    @Override
    public Object getMatchRecommend(Long applyid, Map<String, Object> query) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 MatchGroupMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【联合贷款匹配接口】待实现");
    }

    @Override
    public Object confirm(Long groupid, Map<String, Object> body) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 MatchGroupMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【联合组确认接口】待实现");
    }

    @Override
    public Object getMatchResult(Long applyid, Map<String, Object> query) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 MatchGroupMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【匹配结果查询接口】待实现");
    }
}
