package com.rongxiaotong.controller;

import com.rongxiaotong.common.Result;
import com.rongxiaotong.service.AdminService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;
import com.rongxiaotong.security.RequireRole;
import com.rongxiaotong.security.RoleEnum;


/** Admin控制器 —— 由《概要设计说明书》2.3 分层组件汇总与 3.3 接口设计生成，共 8 个接口。 */
@RestController
@RequireRole({RoleEnum.ADMIN})
public class AdminController {

    @Resource
    private AdminService adminService;

    /**
     * 用户管理接口 —— GET /api/admin/users（对应《概要设计说明书》3.3 接口清单）
     */
    @GetMapping("/api/admin/users")
    public Result<Object> listAdminUsers(@RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(adminService.listAdminUsers(query));
    }

    /**
     * 用户管理接口 —— PUT /api/admin/users/{id}/status（对应《概要设计说明书》3.3 接口清单）
     */
    @PutMapping("/api/admin/users/{id}/status")
    public Result<Object> updateUsersStatus(@PathVariable("id") Long id, @RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(adminService.updateUsersStatus(id, body));
    }

    /**
     * 商品管理接口 —— GET /api/admin/goods（对应《概要设计说明书》3.3 接口清单）
     */
    @GetMapping("/api/admin/goods")
    public Result<Object> listAdminGoods(@RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(adminService.listAdminGoods(query));
    }

    /**
     * 商品管理接口 —— PUT /api/admin/goods/{id}/takedown（对应《概要设计说明书》3.3 接口清单）
     */
    @PutMapping("/api/admin/goods/{id}/takedown")
    public Result<Object> updateGoodsTakedown(@PathVariable("id") Long id, @RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(adminService.updateGoodsTakedown(id, body));
    }

    /**
     * 融资订单监控接口 —— GET /api/admin/finance（对应《概要设计说明书》3.3 接口清单）
     */
    @GetMapping("/api/admin/finance")
    public Result<Object> listAdminFinance(@RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(adminService.listAdminFinance(query));
    }

    /**
     * 合作方审核接口 —— GET /api/admin/partners（对应《概要设计说明书》3.3 接口清单）
     */
    @GetMapping("/api/admin/partners")
    public Result<Object> listAdminPartners(@RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(adminService.listAdminPartners(query));
    }

    /**
     * 合作方审核接口 —— PUT /api/admin/partners/{id}/audit（对应《概要设计说明书》3.3 接口清单）
     */
    @PutMapping("/api/admin/partners/{id}/audit")
    public Result<Object> updatePartnersAudit(@PathVariable("id") Long id, @RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(adminService.updatePartnersAudit(id, body));
    }

    /**
     * 数据统计接口 —— GET /api/admin/stats（对应《概要设计说明书》3.3 接口清单）
     */
    @GetMapping("/api/admin/stats")
    public Result<Object> listAdminStats(@RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(adminService.listAdminStats(query));
    }

    /** 实名认证审核列表（农户 / 投资方 / 合作方）—— GET /api/admin/verify */
    @GetMapping("/api/admin/verify")
    public Result<Object> listAdminVerify(@RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(adminService.listAdminVerify(query));
    }

    /** 实名认证审核 —— PUT /api/admin/verify/{id}（result 2 通过 / 3 驳回） */
    @PutMapping("/api/admin/verify/{id}")
    public Result<Object> updateVerifyAudit(@PathVariable("id") Long id, @RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(adminService.updateVerifyAudit(id, body));
    }

    /** 专家管理列表 —— GET /api/admin/experts */
    @GetMapping("/api/admin/experts")
    public Result<Object> listAdminExperts(@RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(adminService.listAdminExperts(query));
    }

    /** 专家启用 / 停用 —— PUT /api/admin/experts/{id}/status（0 停用 / 1 启用） */
    @PutMapping("/api/admin/experts/{id}/status")
    public Result<Object> updateExpertStatus(@PathVariable("id") Long id, @RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(adminService.updateExpertStatus(id, body));
    }
}
