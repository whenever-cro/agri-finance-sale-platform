package com.rongxiaotong.controller;

import com.rongxiaotong.common.Result;
import com.rongxiaotong.service.PurchaseService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;
import com.rongxiaotong.security.RequireRole;
import com.rongxiaotong.security.RoleEnum;


/** Purchase控制器 —— 由《概要设计说明书》2.3 分层组件汇总与 3.3 接口设计生成，共 4 个接口。 */
@RestController
@RequireRole({RoleEnum.PARTNER, RoleEnum.FARMER, RoleEnum.ADMIN})
public class PurchaseController {

    @Resource
    private PurchaseService purchaseService;

    /**
     * 采购需求发布接口 —— POST /api/purchase（对应《概要设计说明书》3.3 接口清单）
     */
    @PostMapping("/api/purchase")
    public Result<Object> purchase(@RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(purchaseService.purchase(body));
    }

    /**
     * 采购需求浏览接口 —— GET /api/purchase（对应《概要设计说明书》3.3 接口清单）
     */
    @GetMapping("/api/purchase")
    public Result<Object> listPurchase(@RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(purchaseService.listPurchase(query));
    }

    /**
     * 智能匹配推送接口 —— GET /api/purchase/{id}/match（对应《概要设计说明书》3.3 接口清单）
     */
    @GetMapping("/api/purchase/{id}/match")
    public Result<Object> getPurchaseMatch(@PathVariable("id") Long id, @RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(purchaseService.getPurchaseMatch(id, query));
    }

    /**
     * 需求响应接口 —— POST /api/purchase/{id}/respond（对应《概要设计说明书》3.3 接口清单）
     */
    @PostMapping("/api/purchase/{id}/respond")
    public Result<Object> respond(@PathVariable("id") Long id, @RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(purchaseService.respond(id, body));
    }

    /** 需求报价列表 —— GET /api/purchase/{id}/responses */
    @GetMapping("/api/purchase/{id}/responses")
    public Result<Object> listResponses(@PathVariable("id") Long id,
                                        @RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(purchaseService.listResponses(id, query));
    }

    /** 采纳报价 —— PUT /api/purchase/{id}/responses/{responseId}/adopt */
    @PutMapping("/api/purchase/{id}/responses/{responseId}/adopt")
    public Result<Object> adoptResponse(@PathVariable("id") Long id,
                                        @PathVariable("responseId") Long responseId,
                                        @RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(purchaseService.adoptResponse(id, responseId, body));
    }

    /** 关闭采购需求 —— PUT /api/purchase/{id}/close（发布方本人或管理员） */
    @PutMapping("/api/purchase/{id}/close")
    public Result<Object> closePurchase(@PathVariable("id") Long id) {
        return Result.ok(purchaseService.closePurchase(id));
    }
}
