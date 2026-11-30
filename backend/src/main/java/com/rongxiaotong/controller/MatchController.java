package com.rongxiaotong.controller;

import com.rongxiaotong.common.Result;
import com.rongxiaotong.service.MatchService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;
import com.rongxiaotong.security.RequireRole;
import com.rongxiaotong.security.RoleEnum;


/** Match控制器 —— 由《概要设计说明书》2.3 分层组件汇总与 3.3 接口设计生成，共 4 个接口。 */
@RestController
@RequireRole({RoleEnum.FARMER, RoleEnum.ADMIN})
public class MatchController {

    @Resource
    private MatchService matchService;

    /**
     * 授信评估发起接口 —— POST /api/match/evaluate/{applyId}（对应《概要设计说明书》3.3 接口清单）
     */
    @PostMapping("/api/match/evaluate/{applyId}")
    public Result<Object> evaluate(@PathVariable("applyId") Long applyid, @RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(matchService.evaluate(applyid, body));
    }

    /**
     * 联合贷款匹配接口 —— GET /api/match/recommend/{applyId}（对应《概要设计说明书》3.3 接口清单）
     */
    @GetMapping("/api/match/recommend/{applyId}")
    public Result<Object> getMatchRecommend(@PathVariable("applyId") Long applyid, @RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(matchService.getMatchRecommend(applyid, query));
    }

    /**
     * 联合组确认接口 —— POST /api/match/{groupId}/confirm（对应《概要设计说明书》3.3 接口清单）
     */
    @PostMapping("/api/match/{groupId}/confirm")
    public Result<Object> confirm(@PathVariable("groupId") Long groupid, @RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(matchService.confirm(groupid, body));
    }

    /**
     * 匹配结果查询接口 —— GET /api/match/result/{applyId}（对应《概要设计说明书》3.3 接口清单）
     */
    @GetMapping("/api/match/result/{applyId}")
    public Result<Object> getMatchResult(@PathVariable("applyId") Long applyid, @RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(matchService.getMatchResult(applyid, query));
    }
}
