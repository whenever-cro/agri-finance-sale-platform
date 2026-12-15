package com.rongxiaotong.service.impl;

import com.rongxiaotong.common.BizUtil;
import com.rongxiaotong.common.BusinessException;
import com.rongxiaotong.common.ResultCode;
import com.rongxiaotong.dto.QuestionDTO;
import com.rongxiaotong.entity.Answer;
import com.rongxiaotong.entity.Expert;
import com.rongxiaotong.entity.Question;
import com.rongxiaotong.entity.SysUser;
import com.rongxiaotong.mapper.AnswerMapper;
import com.rongxiaotong.mapper.ExpertMapper;
import com.rongxiaotong.mapper.QuestionMapper;
import com.rongxiaotong.mapper.UserMapper;
import com.rongxiaotong.service.QuestionService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/** 农技问答：提问、浏览、专家回复、追问与我的提问，含回复列表。 */
@Service
public class QuestionServiceImpl implements QuestionService {

    @Resource
    private QuestionMapper questionMapper;
    @Resource
    private AnswerMapper answerMapper;
    @Resource
    private ExpertMapper expertMapper;
    @Resource
    private UserMapper userMapper;

    @Override
    public Object question(QuestionDTO body) {
        long uid = BizUtil.requireLogin();
        if (body == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "问题内容不能为空");
        }
        String title = com.rongxiaotong.common.QueryUtil.trim(body.getTitle());
        String content = com.rongxiaotong.common.QueryUtil.trim(body.getContent());
        if (title == null || content == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "问题标题与描述不能为空");
        }
        LocalDateTime now = LocalDateTime.now();
        Question q = new Question();
        q.setAskerId(uid);
        q.setTitle(title);
        q.setContent(content);
        q.setImages(body.getImageUrl());
        q.setExpertId(body.getExpertId());
        q.setStatus(0);
        q.setAnswerCount(0);
        q.setCreateTime(now);
        q.setUpdateTime(now);
        questionMapper.insert(q);
        return questionView(q, true);
    }

    @Override
    public Object listQuestion(Map<String, Object> query) {
        String keyword = BizUtil.str(query, "keyword");
        Integer status = BizUtil.integer(query, "status");
        Long expertId = BizUtil.longVal(query, "expertId");
        List<Question> all = BizUtil.filter(questionMapper.selectAll(), q ->
                (status == null || BizUtil.eq(q.getStatus(), status))
                        && (expertId == null || BizUtil.eq(q.getExpertId(), expertId))
                        && (keyword == null || (q.getTitle() != null && q.getTitle().contains(keyword))
                        || (q.getContent() != null && q.getContent().contains(keyword))));
        all.sort(Comparator.comparing(Question::getCreateTime,
                Comparator.nullsLast(Comparator.reverseOrder())));
        return BizUtil.page(all, query, q -> questionView(q, false));
    }

    @Override
    public Object answer(Long id, Map<String, Object> body) {
        long uid = BizUtil.requireLogin();
        Question q = requireQuestion(id);
        if (body == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "回复内容不能为空");
        }
        String content = BizUtil.str(body, "content");
        if (content == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "回复内容不能为空");
        }
        boolean expert = isExpert(uid) || BizUtil.isAdmin();
        if (!expert && !BizUtil.eq(q.getAskerId(), uid)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "仅专家或提问人本人可回复");
        }
        Answer a = new Answer();
        a.setQuestionId(id);
        a.setResponderId(uid);
        a.setContent(content);
        a.setParentId(null);
        a.setIsExpert(expert ? 1 : 0);
        a.setCreateTime(LocalDateTime.now());
        answerMapper.insert(a);
        q.setAnswerCount(BizUtil.nvl(q.getAnswerCount(), 0) + 1);
        if (BizUtil.eq(q.getStatus(), 0)) {
            q.setStatus(1);
        }
        q.setUpdateTime(LocalDateTime.now());
        questionMapper.updateById(q);
        if (expert && q.getExpertId() != null) {
            Expert e = expertMapper.selectById(q.getExpertId());
            if (e != null) {
                e.setAnsweredCount(BizUtil.nvl(e.getAnsweredCount(), 0) + 1);
                expertMapper.updateById(e);
            }
        }
        Map<String, Object> out = answerView(a);
        out.put("question", questionView(q, true));
        return out;
    }

    @Override
    public Object createFollowup(Long id, Map<String, Object> body) {
        long uid = BizUtil.requireLogin();
        Question q = requireQuestion(id);
        if (!BizUtil.eq(q.getAskerId(), uid) && !BizUtil.isAdmin()) {
            throw new BusinessException(ResultCode.FORBIDDEN, "仅提问人可追问");
        }
        if (body == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "追问内容不能为空");
        }
        String content = BizUtil.str(body, "content");
        if (content == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "追问内容不能为空");
        }
        Answer a = new Answer();
        a.setQuestionId(id);
        a.setResponderId(uid);
        a.setContent(content);
        a.setParentId(BizUtil.longVal(body, "parentId"));
        a.setIsExpert(0);
        a.setCreateTime(LocalDateTime.now());
        answerMapper.insert(a);
        q.setAnswerCount(BizUtil.nvl(q.getAnswerCount(), 0) + 1);
        q.setUpdateTime(LocalDateTime.now());
        questionMapper.updateById(q);
        Map<String, Object> out = answerView(a);
        out.put("message", "追问已提交");
        return out;
    }

    @Override
    public Object listQuestionMy(Map<String, Object> query) {
        long uid = BizUtil.requireLogin();
        List<Question> all = BizUtil.filter(questionMapper.selectAll(),
                q -> BizUtil.eq(q.getAskerId(), uid));
        all.sort(Comparator.comparing(Question::getCreateTime,
                Comparator.nullsLast(Comparator.reverseOrder())));
        return BizUtil.page(all, query, q -> questionView(q, false));
    }

    @Override
    public Object getQuestion(Long id, Map<String, Object> query) {
        return questionView(requireQuestion(id), true);
    }

    @Override
    public Object resolveQuestion(Long id) {
        long uid = BizUtil.requireLogin();
        Question q = requireQuestion(id);
        if (!BizUtil.eq(q.getAskerId(), uid) && !BizUtil.isAdmin()) {
            throw new BusinessException(ResultCode.FORBIDDEN, "仅提问人本人或管理员可结贴");
        }
        if (BizUtil.eq(q.getStatus(), 2)) {
            throw new BusinessException(ResultCode.CONFLICT, "该问题已结贴");
        }
        if (!BizUtil.eq(q.getStatus(), 1)) {
            throw new BusinessException(ResultCode.CONFLICT, "问题尚无回复，暂不可结贴");
        }
        q.setStatus(2);
        q.setUpdateTime(LocalDateTime.now());
        questionMapper.updateById(q);
        Map<String, Object> out = questionView(q, true);
        out.put("message", "问题已标记为已解决");
        return out;
    }

    private boolean isExpert(long uid) {
        return expertMapper.selectAll().stream()
                .anyMatch(e -> BizUtil.eq(e.getUserId(), uid) && BizUtil.eq(e.getStatus(), 1));
    }

    private Question requireQuestion(Long id) {
        Question q = id == null ? null : questionMapper.selectById(id);
        if (q == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "问题不存在");
        }
        return q;
    }

    private Map<String, Object> answerView(Answer a) {
        SysUser u = userMapper.selectById(a.getResponderId());
        return BizUtil.m("answerId", a.getAnswerId(), "questionId", a.getQuestionId(),
                "responderId", a.getResponderId(),
                "responderName", u == null ? "平台用户" : BizUtil.nvl(u.getRealName(), u.getUsername()),
                "content", a.getContent(), "parentId", a.getParentId(),
                "isExpert", a.getIsExpert(), "createTime", BizUtil.ts(a.getCreateTime()));
    }

    private Map<String, Object> questionView(Question q, boolean withAnswers) {
        SysUser u = userMapper.selectById(q.getAskerId());
        Expert e = q.getExpertId() == null ? null : expertMapper.selectById(q.getExpertId());
        Map<String, Object> out = BizUtil.m("questionId", q.getQuestionId(),
                "askerId", q.getAskerId(),
                "askerName", u == null ? "平台用户" : BizUtil.nvl(u.getRealName(), u.getUsername()),
                "title", q.getTitle(), "content", q.getContent(), "images", q.getImages(),
                "expertId", q.getExpertId(), "expertName", e == null ? null : e.getName(),
                "status", q.getStatus(),
                "statusText", BizUtil.eq(q.getStatus(), 2) ? "已解决" :
                        BizUtil.eq(q.getStatus(), 1) ? "已回答" : "待回答",
                "answerCount", q.getAnswerCount(),
                "createTime", BizUtil.ts(q.getCreateTime()),
                "updateTime", BizUtil.ts(q.getUpdateTime()));
        if (withAnswers) {
            List<Answer> answers = BizUtil.filter(answerMapper.selectAll(),
                    a -> BizUtil.eq(a.getQuestionId(), q.getQuestionId()));
            answers.sort(Comparator.comparing(Answer::getCreateTime,
                    Comparator.nullsLast(Comparator.naturalOrder())));
            List<Map<String, Object>> rows = new ArrayList<>();
            for (Answer a : answers) {
                rows.add(answerView(a));
            }
            out.put("answers", rows);
        }
        return out;
    }
}
