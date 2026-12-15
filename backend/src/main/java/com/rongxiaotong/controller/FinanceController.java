package com.rongxiaotong.controller;

import com.rongxiaotong.common.Result;
import com.rongxiaotong.service.FinanceService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;
import com.rongxiaotong.dto.FinanceApplyDTO;
import com.rongxiaotong.security.RequireRole;
import com.rongxiaotong.security.RoleEnum;


/** Finance控制器 —— 由《概要设计说明书》2.3 分层组件汇总与 3.3 接口设计生成，共 5 个接口。 */
@RestController
@RequireRole({RoleEnum.FARMER, RoleEnum.ADMIN})
public class FinanceController {

    @Resource
    private FinanceService financeService;

    /**
     * 融资申请提交接口 —— POST /api/finance/apply（对应《概要设计说明书》3.3 接口清单）
     */
    @PostMapping("/api/finance/apply")
    public Result<Object> apply(@RequestBody(required = false) FinanceApplyDTO body) {
        return Result.ok(financeService.apply(body));
    }

    /**
     * 申请资料上传接口 —— POST /api/finance/{id}/materials（对应《概要设计说明书》3.3 接口清单）
     */
    @PostMapping("/api/finance/{id}/materials")
    public Result<Object> createMaterials(@PathVariable("id") Long id, @RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(financeService.createMaterials(id, body));
    }

    /**
     * 申请记录查询接口 —— GET /api/finance/list（对应《概要设计说明书》3.3 接口清单）
     */
    @GetMapping("/api/finance/list")
    public Result<Object> listFinanceList(@RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(financeService.listFinanceList(query));
    }

    /**
     * 申请详情查询接口 —— GET /api/finance/{id}（对应《概要设计说明书》3.3 接口清单）
     */
    @GetMapping("/api/finance/{id}")
    public Result<Object> getFinance(@PathVariable("id") Long id, @RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(financeService.getFinance(id, query));
    }

    /**
     * 申请撤回接口 —— PUT /api/finance/{id}/withdraw（对应《概要设计说明书》3.3 接口清单）
     */
    @PutMapping("/api/finance/{id}/withdraw")
    public Result<Object> updateFinanceWithdraw(@PathVariable("id") Long id, @RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(financeService.updateFinanceWithdraw(id, body));
    }

    /**
     * 驳回 / 撤回后重新提交 —— POST /api/finance/{id}/resubmit（可同时修改金额、用途、期限与还款来源）
     */
    @PostMapping("/api/finance/{id}/resubmit")
    public Result<Object> resubmit(@PathVariable("id") Long id, @RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(financeService.resubmit(id, body));
    }
}
