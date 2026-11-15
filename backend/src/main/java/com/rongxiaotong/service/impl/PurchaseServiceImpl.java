package com.rongxiaotong.service.impl;

import com.rongxiaotong.common.BusinessException;
import com.rongxiaotong.common.ResultCode;
import com.rongxiaotong.mapper.PurchaseMapper;
import com.rongxiaotong.service.PurchaseService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

/** Purchase服务 默认骨架实现：业务方法标记 TODO，待逐模块补全。 */
@Service
public class PurchaseServiceImpl implements PurchaseService {

    @Resource
    private PurchaseMapper purchaseMapper;

    @Override
    public Object purchase(Map<String, Object> body) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 PurchaseMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【采购需求发布接口】待实现");
    }

    @Override
    public Object listPurchase(Map<String, Object> query) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 PurchaseMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【采购需求浏览接口】待实现");
    }

    @Override
    public Object getPurchaseMatch(Long id, Map<String, Object> query) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 PurchaseMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【智能匹配推送接口】待实现");
    }

    @Override
    public Object respond(Long id, Map<String, Object> body) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 PurchaseMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【需求响应接口】待实现");
    }
}
