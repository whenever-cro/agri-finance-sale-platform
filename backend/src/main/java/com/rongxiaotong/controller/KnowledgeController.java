package com.rongxiaotong.controller;

import com.rongxiaotong.common.Result;
import com.rongxiaotong.service.KnowledgeService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

/** Knowledge控制器 —— 由《概要设计说明书》2.3 分层组件汇总与 3.3 接口设计生成，共 4 个接口。 */
@RestController
public class KnowledgeController {

    @Resource
    private KnowledgeService knowledgeService;

    /**
     * 文章发布接口 —— POST /api/knowledge（对应《概要设计说明书》3.3 接口清单）
     */
    @PostMapping("/api/knowledge")
    public Result<Object> knowledge(@RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(knowledgeService.knowledge(body));
    }

    /**
     * 分类列表接口 —— GET /api/knowledge/categories（对应《概要设计说明书》3.3 接口清单）
     */
    @GetMapping("/api/knowledge/categories")
    public Result<Object> listKnowledgeCategories(@RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(knowledgeService.listKnowledgeCategories(query));
    }

    /**
     * 文章浏览接口 —— GET /api/knowledge（对应《概要设计说明书》3.3 接口清单）
     */
    @GetMapping("/api/knowledge")
    public Result<Object> listKnowledge(@RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(knowledgeService.listKnowledge(query));
    }

    /**
     * 文章详情接口 —— GET /api/knowledge/{id}（对应《概要设计说明书》3.3 接口清单）
     */
    @GetMapping("/api/knowledge/{id}")
    public Result<Object> getKnowledge(@PathVariable("id") Long id, @RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(knowledgeService.getKnowledge(id, query));
    }

    /** 文章编辑接口 —— PUT /api/knowledge/{id}（作者本人或管理员） */
    @PutMapping("/api/knowledge/{id}")
    public Result<Object> updateKnowledge(@PathVariable("id") Long id, @RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(knowledgeService.updateKnowledge(id, body));
    }

    /** 文章上下架接口 —— PUT /api/knowledge/{id}/status（0 草稿 / 1 已发布 / 2 已下架） */
    @PutMapping("/api/knowledge/{id}/status")
    public Result<Object> updateKnowledgeStatus(@PathVariable("id") Long id, @RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(knowledgeService.updateKnowledgeStatus(id, body));
    }

    /** 文章删除接口 —— DELETE /api/knowledge/{id}（作者本人或管理员） */
    @DeleteMapping("/api/knowledge/{id}")
    public Result<Object> deleteKnowledge(@PathVariable("id") Long id) {
        return Result.ok(knowledgeService.deleteKnowledge(id));
    }
}
