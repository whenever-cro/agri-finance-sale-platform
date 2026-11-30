package com.rongxiaotong.service.impl;

import com.rongxiaotong.common.BizUtil;
import com.rongxiaotong.common.BusinessException;
import com.rongxiaotong.common.ResultCode;
import com.rongxiaotong.entity.Appointment;
import com.rongxiaotong.entity.Expert;
import com.rongxiaotong.entity.Question;
import com.rongxiaotong.mapper.AppointmentMapper;
import com.rongxiaotong.mapper.ExpertMapper;
import com.rongxiaotong.mapper.QuestionMapper;
import com.rongxiaotong.service.ExpertService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/** 农技专家：专家列表与详情（含擅长领域筛选与近期解答）。 */
@Service
public class ExpertServiceImpl implements ExpertService {

    @Resource
    private ExpertMapper expertMapper;
    @Resource
    private QuestionMapper questionMapper;
    @Resource
    private AppointmentMapper appointmentMapper;

    @Override
    public Object listExpert(Map<String, Object> query) {
        String field = BizUtil.str(query, "field");
        String keyword = BizUtil.str(query, "keyword");
        List<Expert> all = BizUtil.filter(expertMapper.selectAll(), e ->
                BizUtil.eq(e.getStatus(), 1)
                        && (field == null || field.equals(e.getField()))
                        && (keyword == null || (e.getName() != null && e.getName().contains(keyword))
                        || (e.getField() != null && e.getField().contains(keyword))));
        all.sort(Comparator.comparing(Expert::getRating,
                Comparator.nullsLast(Comparator.reverseOrder())));
        return BizUtil.page(all, query, e -> expertView(e, false));
    }

    @Override
    public Object getExpert(Long id, Map<String, Object> query) {
        Expert e = id == null ? null : expertMapper.selectById(id);
        if (e == null || !BizUtil.eq(e.getStatus(), 1)) {
            throw new BusinessException(ResultCode.NOT_FOUND, "专家不存在或已停用");
        }
        return expertView(e, true);
    }

    private Map<String, Object> expertView(Expert e, boolean withExtra) {
        Map<String, Object> out = BizUtil.m("expertId", e.getExpertId(),
                "userId", e.getUserId(), "name", e.getName(), "field", e.getField(),
                "title", e.getTitle(), "intro", e.getIntro(), "rating", e.getRating(),
                "answeredCount", e.getAnsweredCount(), "avatar", e.getAvatar(),
                "status", e.getStatus());
        if (withExtra) {
            List<Map<String, Object>> recent = new ArrayList<>();
            List<Question> qs = BizUtil.filter(questionMapper.selectAll(),
                    q -> BizUtil.eq(q.getExpertId(), e.getExpertId()));
            qs.sort(Comparator.comparing(Question::getCreateTime,
                    Comparator.nullsLast(Comparator.reverseOrder())));
            for (Question q : qs.subList(0, Math.min(5, qs.size()))) {
                recent.add(BizUtil.m("questionId", q.getQuestionId(), "title", q.getTitle(),
                        "status", q.getStatus(), "createTime", BizUtil.ts(q.getCreateTime())));
            }
            out.put("recentQuestions", recent);
            long bookingCount = appointmentMapper.selectAll().stream()
                    .filter(a -> BizUtil.eq(a.getExpertId(), e.getExpertId())
                            && !BizUtil.eq(a.getStatus(), 4)).count();
            out.put("bookingCount", bookingCount);
        }
        return out;
    }
}
