package com.rongxiaotong.service.impl;

import com.rongxiaotong.common.BusinessException;
import com.rongxiaotong.common.ResultCode;
import com.rongxiaotong.mapper.QuestionMapper;
import com.rongxiaotong.service.QuestionService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;
import com.rongxiaotong.dto.QuestionDTO;

/** Question服务 默认骨架实现：业务方法标记 TODO，待逐模块补全。 */
@Service
public class QuestionServiceImpl implements QuestionService {

    @Resource
    private QuestionMapper questionMapper;

    @Override
    public Object question(QuestionDTO body) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 QuestionMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【问题提交接口】待实现");
    }

    @Override
    public Object listQuestion(Map<String, Object> query) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 QuestionMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【问题浏览接口】待实现");
    }

    @Override
    public Object answer(Long id, Map<String, Object> body) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 QuestionMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【专家回复接口】待实现");
    }

    @Override
    public Object createFollowup(Long id, Map<String, Object> body) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 QuestionMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【追问接口】待实现");
    }

    @Override
    public Object listQuestionMy(Map<String, Object> query) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 QuestionMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【我的提问接口】待实现");
    }
}
