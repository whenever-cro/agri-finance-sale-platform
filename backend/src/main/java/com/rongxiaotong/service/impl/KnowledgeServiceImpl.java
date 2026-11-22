package com.rongxiaotong.service.impl;

import com.rongxiaotong.common.BusinessException;
import com.rongxiaotong.common.PageResult;
import com.rongxiaotong.common.QueryUtil;
import com.rongxiaotong.common.ResultCode;
import com.rongxiaotong.entity.KnowledgeArticle;
import com.rongxiaotong.mapper.KnowledgeMapper;
import com.rongxiaotong.security.UserContext;
import com.rongxiaotong.service.KnowledgeService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 农技服务模块：文章发布、分类列表、分页浏览与详情（详情自动累加阅读量）。 */
@Service
public class KnowledgeServiceImpl implements KnowledgeService {

    @Resource
    private KnowledgeMapper knowledgeMapper;

    @Override
    public Object knowledge(Map<String, Object> body) {
        Long uid = UserContext.getUserId();
        if (uid == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "请先登录");
        }
        if (body == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "文章内容不能为空");
        }
        String title = QueryUtil.str(body, "title");
        String category = QueryUtil.str(body, "category");
        String content = QueryUtil.str(body, "content");
        if (title == null || category == null || content == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "文章标题、分类与正文不能为空");
        }
        LocalDateTime now = LocalDateTime.now();
        KnowledgeArticle article = new KnowledgeArticle();
        article.setAuthorId(uid);
        article.setTitle(title);
        article.setCategory(category);
        article.setContent(content);
        article.setViewCount(0);
        article.setStatus(1);
        article.setPublishTime(now);
        article.setUpdateTime(now);
        knowledgeMapper.insert(article);
        return articleMap(article);
    }

    @Override
    public Object listKnowledgeCategories(Map<String, Object> query) {
        return knowledgeMapper.selectCategories();
    }

    @Override
    public Object listKnowledge(Map<String, Object> query) {
        int page = QueryUtil.page(query);
        int size = QueryUtil.size(query);
        String category = QueryUtil.str(query, "category");
        String keyword = QueryUtil.str(query, "keyword");
        List<KnowledgeArticle> list = knowledgeMapper.selectPage(
                category, keyword, 1, (page - 1) * size, size);
        long total = knowledgeMapper.countPage(category, keyword, 1);
        List<Map<String, Object>> rows = new ArrayList<>();
        for (KnowledgeArticle article : list) {
            rows.add(articleMap(article));
        }
        return PageResult.of(rows, total, page, size);
    }

    @Override
    public Object getKnowledge(Long id, Map<String, Object> query) {
        KnowledgeArticle article = id == null ? null : knowledgeMapper.selectById(id);
        if (article == null || article.getStatus() == null || article.getStatus() != 1) {
            throw new BusinessException(ResultCode.NOT_FOUND, "文章不存在或已下架");
        }
        knowledgeMapper.incrementView(id);
        Map<String, Object> out = articleMap(article);
        int views = (article.getViewCount() == null ? 0 : article.getViewCount()) + 1;
        out.put("viewCount", views);
        return out;
    }

    private Map<String, Object> articleMap(KnowledgeArticle article) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("articleId", article.getArticleId());
        m.put("authorId", article.getAuthorId());
        m.put("title", article.getTitle());
        m.put("category", article.getCategory());
        m.put("content", article.getContent());
        m.put("viewCount", article.getViewCount());
        m.put("status", article.getStatus());
        m.put("publishTime", article.getPublishTime() == null ? null : article.getPublishTime().toString());
        m.put("updateTime", article.getUpdateTime() == null ? null : article.getUpdateTime().toString());
        return m;
    }
}
