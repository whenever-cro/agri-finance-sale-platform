package com.rongxiaotong.service;

import java.util.Map;

/** Notice服务 —— 业务逻辑层，方法由《概要设计说明书》3.3 接口清单生成。 */
public interface NoticeService {

    /** 公告发布接口 —— POST /api/notice */
    Object notice(Map<String, Object> body);

    /** 公告列表接口 —— GET /api/notice */
    Object listNotice(Map<String, Object> query);

    /** 管理端公告列表（含草稿 / 已下线）—— GET /api/notice/all */
    Object listAllNotices(Map<String, Object> query);

    /** 公告编辑接口 —— PUT /api/notice/{id} */
    Object updateNotice(Long id, Map<String, Object> body);

    /** 公告删除接口 —— DELETE /api/notice/{id} */
    Object deleteNotice(Long id, Map<String, Object> query);
}
