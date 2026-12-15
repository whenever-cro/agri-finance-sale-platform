package com.rongxiaotong.controller;

import com.rongxiaotong.common.Result;
import com.rongxiaotong.service.QuestionService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;
import com.rongxiaotong.dto.QuestionDTO;

/** Question控制器 —— 由《概要设计说明书》2.3 分层组件汇总与 3.3 接口设计生成，共 5 个接口。 */
@RestController
public class QuestionController {

    @Resource
    private QuestionService questionService;

    /**
     * 问题提交接口 —— POST /api/question（对应《概要设计说明书》3.3 接口清单）
     */
    @PostMapping("/api/question")
    public Result<Object> question(@RequestBody(required = false) QuestionDTO body) {
        return Result.ok(questionService.question(body));
    }

    /**
     * 问题浏览接口 —— GET /api/question（对应《概要设计说明书》3.3 接口清单）
     */
    @GetMapping("/api/question")
    public Result<Object> listQuestion(@RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(questionService.listQuestion(query));
    }

    /**
     * 专家回复接口 —— POST /api/question/{id}/answer（对应《概要设计说明书》3.3 接口清单）
     */
    @PostMapping("/api/question/{id}/answer")
    public Result<Object> answer(@PathVariable("id") Long id, @RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(questionService.answer(id, body));
    }

    /**
     * 追问接口 —— POST /api/question/{id}/followup（对应《概要设计说明书》3.3 接口清单）
     */
    @PostMapping("/api/question/{id}/followup")
    public Result<Object> createFollowup(@PathVariable("id") Long id, @RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(questionService.createFollowup(id, body));
    }

    /**
     * 我的提问接口 —— GET /api/question/my（对应《概要设计说明书》3.3 接口清单）
     */
    @GetMapping("/api/question/my")
    public Result<Object> listQuestionMy(@RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(questionService.listQuestionMy(query));
    }

    /** 问题详情（含回复列表）—— GET /api/question/{id} */
    @GetMapping("/api/question/{id}")
    public Result<Object> getQuestion(@PathVariable("id") Long id,
                                      @RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(questionService.getQuestion(id, query));
    }

    /** 问题结贴（标记已解决）—— PUT /api/question/{id}/resolve（提问人本人或管理员） */
    @PutMapping("/api/question/{id}/resolve")
    public Result<Object> resolveQuestion(@PathVariable("id") Long id) {
        return Result.ok(questionService.resolveQuestion(id));
    }
}
