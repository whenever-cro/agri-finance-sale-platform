package com.rongxiaotong.service;

import java.util.Map;
import com.rongxiaotong.dto.QuestionDTO;

/** Question服务 —— 业务逻辑层，方法由《概要设计说明书》3.3 接口清单生成。 */
public interface QuestionService {

    /** 问题提交接口 —— POST /api/question */
    Object question(QuestionDTO body);

    /** 问题浏览接口 —— GET /api/question */
    Object listQuestion(Map<String, Object> query);

    /** 专家回复接口 —— POST /api/question/{id}/answer */
    Object answer(Long id, Map<String, Object> body);

    /** 追问接口 —— POST /api/question/{id}/followup */
    Object createFollowup(Long id, Map<String, Object> body);

    /** 我的提问接口 —— GET /api/question/my */
    Object listQuestionMy(Map<String, Object> query);

    /** 问题详情（含回复列表）—— GET /api/question/{id} */
    Object getQuestion(Long id, Map<String, Object> query);

    /** 问题结贴（标记已解决）—— PUT /api/question/{id}/resolve */
    Object resolveQuestion(Long id);
}
