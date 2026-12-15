package com.rongxiaotong.controller;

import com.rongxiaotong.common.Result;
import com.rongxiaotong.service.NoticeService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

/** Notice控制器 —— 由《概要设计说明书》2.3 分层组件汇总与 3.3 接口设计生成，共 4 个接口。 */
@RestController
public class NoticeController {

    @Resource
    private NoticeService noticeService;

    /**
     * 公告发布接口 —— POST /api/notice（对应《概要设计说明书》3.3 接口清单）
     */
    @PostMapping("/api/notice")
    public Result<Object> notice(@RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(noticeService.notice(body));
    }

    /**
     * 公告列表接口 —— GET /api/notice（对应《概要设计说明书》3.3 接口清单）
     */
    @GetMapping("/api/notice")
    public Result<Object> listNotice(@RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(noticeService.listNotice(query));
    }

    /**
     * 管理端公告列表（含草稿 / 已下线）—— GET /api/notice/all（仅管理员）
     */
    @GetMapping("/api/notice/all")
    public Result<Object> listAllNotices(@RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(noticeService.listAllNotices(query));
    }

    /**
     * 公告编辑接口 —— PUT /api/notice/{id}（对应《概要设计说明书》3.3 接口清单）
     */
    @PutMapping("/api/notice/{id}")
    public Result<Object> updateNotice(@PathVariable("id") Long id, @RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(noticeService.updateNotice(id, body));
    }

    /**
     * 公告删除接口 —— DELETE /api/notice/{id}（对应《概要设计说明书》3.3 接口清单）
     */
    @DeleteMapping("/api/notice/{id}")
    public Result<Object> deleteNotice(@PathVariable("id") Long id, @RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(noticeService.deleteNotice(id, query));
    }
}
