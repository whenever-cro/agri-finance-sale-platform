package com.rongxiaotong.service.impl;

import com.rongxiaotong.common.BusinessException;
import com.rongxiaotong.common.ResultCode;
import com.rongxiaotong.mapper.NoticeMapper;
import com.rongxiaotong.service.NoticeService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

/** Notice服务 默认骨架实现：业务方法标记 TODO，待逐模块补全。 */
@Service
public class NoticeServiceImpl implements NoticeService {

    @Resource
    private NoticeMapper noticeMapper;

    @Override
    public Object notice(Map<String, Object> body) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 NoticeMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【公告发布接口】待实现");
    }

    @Override
    public Object listNotice(Map<String, Object> query) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 NoticeMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【公告列表接口】待实现");
    }

    @Override
    public Object updateNotice(Long id, Map<String, Object> body) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 NoticeMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【公告编辑接口】待实现");
    }

    @Override
    public Object deleteNotice(Long id, Map<String, Object> query) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 NoticeMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【公告删除接口】待实现");
    }
}
