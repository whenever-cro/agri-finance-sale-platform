package com.rongxiaotong.service.impl;

import com.rongxiaotong.common.BusinessException;
import com.rongxiaotong.common.ResultCode;
import com.rongxiaotong.mapper.KnowledgeMapper;
import com.rongxiaotong.service.KnowledgeService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

/** Knowledge服务 默认骨架实现：业务方法标记 TODO，待逐模块补全。 */
@Service
public class KnowledgeServiceImpl implements KnowledgeService {

    @Resource
    private KnowledgeMapper knowledgeMapper;

    @Override
    public Object knowledge(Map<String, Object> body) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 KnowledgeMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【文章发布接口】待实现");
    }

    @Override
    public Object listKnowledgeCategories(Map<String, Object> query) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 KnowledgeMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【分类列表接口】待实现");
    }

    @Override
    public Object listKnowledge(Map<String, Object> query) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 KnowledgeMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【文章浏览接口】待实现");
    }

    @Override
    public Object getKnowledge(Long id, Map<String, Object> query) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 KnowledgeMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【文章详情接口】待实现");
    }
}
