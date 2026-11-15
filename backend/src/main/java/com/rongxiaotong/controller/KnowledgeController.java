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
}
