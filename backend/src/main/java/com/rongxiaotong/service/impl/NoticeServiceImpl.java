package com.rongxiaotong.service.impl;

import com.rongxiaotong.common.BizUtil;
import com.rongxiaotong.common.BusinessException;
import com.rongxiaotong.common.PageResult;
import com.rongxiaotong.common.QueryUtil;
import com.rongxiaotong.common.ResultCode;
import com.rongxiaotong.entity.Notice;
import com.rongxiaotong.mapper.NoticeMapper;
import com.rongxiaotong.security.UserContext;
import com.rongxiaotong.service.NoticeService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 系统管理模块：公告发布、分页浏览、编辑与删除（写操作仅管理员）。 */
@Service
public class NoticeServiceImpl implements NoticeService {

    @Resource
    private NoticeMapper noticeMapper;

    @Override
    public Object notice(Map<String, Object> body) {
        requireAdmin();
        if (body == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "公告内容不能为空");
        }
        String title = QueryUtil.str(body, "title");
        String content = QueryUtil.str(body, "content");
        if (title == null || content == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "公告标题与正文不能为空");
        }
        Integer status = QueryUtil.integer(body, "status", 1);
        if (status == null || status < 0 || status > 2) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "状态取值需为 0 草稿 / 1 已发布 / 2 已下线");
        }
        LocalDateTime now = LocalDateTime.now();
        Notice notice = new Notice();
        notice.setAdminId(UserContext.getUserId());
        notice.setTitle(title);
        notice.setContent(content);
        notice.setStatus(status);
        notice.setPublishTime(status == 1 ? now : null);
        notice.setUpdateTime(now);
        noticeMapper.insert(notice);
        return noticeMap(notice);
    }

    @Override
    public Object listNotice(Map<String, Object> query) {
        int page = QueryUtil.page(query);
        int size = QueryUtil.size(query);
        List<Notice> list = noticeMapper.selectPublished((page - 1) * size, size);
        long total = noticeMapper.countPublished();
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Notice notice : list) {
            rows.add(noticeMap(notice));
        }
        return PageResult.of(rows, total, page, size);
    }

    @Override
    public Object listAllNotices(Map<String, Object> query) {
        requireAdmin();
        Integer status = QueryUtil.integer(query, "status", null);
        List<Notice> all = BizUtil.filter(noticeMapper.selectAll(),
                n -> status == null || (n.getStatus() != null && n.getStatus() == status));
        all.sort(Comparator.comparing(Notice::getUpdateTime,
                Comparator.nullsLast(Comparator.reverseOrder())));
        return BizUtil.page(all, query, this::noticeMap);
    }

    @Override
    public Object updateNotice(Long id, Map<String, Object> body) {
        requireAdmin();
        Notice notice = id == null ? null : noticeMapper.selectById(id);
        if (notice == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "公告不存在");
        }
        if (body == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "修改内容不能为空");
        }
        String title = QueryUtil.str(body, "title");
        String content = QueryUtil.str(body, "content");
        Integer status = QueryUtil.integer(body, "status", null);
        if (title != null) {
            notice.setTitle(title);
        }
        if (content != null) {
            notice.setContent(content);
        }
        if (status != null) {
            notice.setStatus(status);
        }
        notice.setUpdateTime(LocalDateTime.now());
        noticeMapper.updateById(notice);
        return noticeMap(notice);
    }

    @Override
    public Object deleteNotice(Long id, Map<String, Object> query) {
        requireAdmin();
        Notice notice = id == null ? null : noticeMapper.selectById(id);
        if (notice == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "公告不存在");
        }
        noticeMapper.deleteById(id);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("message", "公告已删除");
        out.put("noticeId", id);
        return out;
    }

    private void requireAdmin() {
        Integer role = UserContext.getRole();
        if (role == null || role != 9) {
            throw new BusinessException(ResultCode.FORBIDDEN, "仅管理员可管理公告");
        }
    }

    private Map<String, Object> noticeMap(Notice notice) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("noticeId", notice.getNoticeId());
        m.put("adminId", notice.getAdminId());
        m.put("title", notice.getTitle());
        m.put("content", notice.getContent());
        m.put("status", notice.getStatus());
        m.put("publishTime", notice.getPublishTime() == null ? null : notice.getPublishTime().toString());
        m.put("updateTime", notice.getUpdateTime() == null ? null : notice.getUpdateTime().toString());
        return m;
    }
}
