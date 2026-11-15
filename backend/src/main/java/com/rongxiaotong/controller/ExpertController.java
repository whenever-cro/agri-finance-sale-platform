package com.rongxiaotong.controller;

import com.rongxiaotong.common.Result;
import com.rongxiaotong.service.ExpertService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

/** Expert控制器 —— 由《概要设计说明书》2.3 分层组件汇总与 3.3 接口设计生成，共 2 个接口。 */
@RestController
public class ExpertController {

    @Resource
    private ExpertService expertService;

    /**
     * 专家列表接口 —— GET /api/expert（对应《概要设计说明书》3.3 接口清单）
     */
    @GetMapping("/api/expert")
    public Result<Object> listExpert(@RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(expertService.listExpert(query));
    }

    /**
     * 专家详情接口 —— GET /api/expert/{id}（对应《概要设计说明书》3.3 接口清单）
     */
    @GetMapping("/api/expert/{id}")
    public Result<Object> getExpert(@PathVariable("id") Long id, @RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(expertService.getExpert(id, query));
    }
}
