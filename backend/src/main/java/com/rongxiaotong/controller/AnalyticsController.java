package com.rongxiaotong.controller;

import com.rongxiaotong.common.Result;
import com.rongxiaotong.service.RiskService;
import com.rongxiaotong.service.StatsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Map;

/** 风控与统计查询接口（供管理端、审核端页面直接调用）。 */
@RestController
@RequestMapping("/api")
public class AnalyticsController {

    @Resource
    private RiskService riskService;
    @Resource
    private StatsService statsService;

    /** 授信评估：GET /api/risk/credit?farmerId=&amount= */
    @GetMapping("/risk/credit")
    public Result<Object> credit(@RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(riskService.evaluateCredit(query));
    }

    /** 风控画像：GET /api/risk/profile?farmerId= */
    @GetMapping("/risk/profile")
    public Result<Object> profile(@RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(riskService.riskProfile(query));
    }

    /** 平台运营概览：GET /api/stats/overview */
    @GetMapping("/stats/overview")
    public Result<Object> overview(@RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(statsService.overview(query));
    }

    /** 销售统计：GET /api/stats/sales */
    @GetMapping("/stats/sales")
    public Result<Object> sales(@RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(statsService.salesStats(query));
    }
}
