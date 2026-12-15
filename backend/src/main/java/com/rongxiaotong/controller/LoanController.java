package com.rongxiaotong.controller;

import com.rongxiaotong.common.Result;
import com.rongxiaotong.service.LoanService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;
import com.rongxiaotong.security.RequireRole;
import com.rongxiaotong.security.RoleEnum;


/** Loan控制器 —— 由《概要设计说明书》2.3 分层组件汇总与 3.3 接口设计生成，共 6 个接口。 */
@RestController
public class LoanController {

    @Resource
    private LoanService loanService;

    /**
     * 放款登记接口 —— POST /api/loan/disburse（对应《概要设计说明书》3.3 接口清单）
     */
    @RequireRole({RoleEnum.INVESTOR, RoleEnum.ADMIN})
    @PostMapping("/api/loan/disburse")
    public Result<Object> disburse(@RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(loanService.disburse(body));
    }

    /**
     * 放款进度查询接口 —— GET /api/loan/{applyId}/progress（借款农户本人、投资方与管理员可见）
     */
    @GetMapping("/api/loan/{applyId}/progress")
    public Result<Object> getLoanProgress(@PathVariable("applyId") Long applyid, @RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(loanService.getLoanProgress(applyid, query));
    }

    /**
     * 还款计划查询接口 —— GET /api/loan/{applyId}/repayment（借款农户本人、投资方与管理员可见）
     */
    @GetMapping("/api/loan/{applyId}/repayment")
    public Result<Object> getLoanRepayment(@PathVariable("applyId") Long applyid, @RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(loanService.getLoanRepayment(applyid, query));
    }

    /**
     * 按期还款登记接口 —— POST /api/loan/{applyId}/repay（借款农户本人或管理员）
     */
    @PostMapping("/api/loan/{applyId}/repay")
    public Result<Object> repay(@PathVariable("applyId") Long applyid, @RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(loanService.repay(applyid, body));
    }

    /**
     * 融资订单管理接口 —— GET /api/loan/admin/list（对应《概要设计说明书》3.3 接口清单）
     */
    @RequireRole({RoleEnum.INVESTOR, RoleEnum.ADMIN})
    @GetMapping("/api/loan/admin/list")
    public Result<Object> listAdminList(@RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(loanService.listAdminList(query));
    }

    /** 待放款申请列表（status=3）—— GET /api/loan/pending */
    @RequireRole({RoleEnum.INVESTOR, RoleEnum.ADMIN})
    @GetMapping("/api/loan/pending")
    public Result<Object> listPending(@RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(loanService.listPending(query));
    }
}
