package com.rongxiaotong.controller;

import com.rongxiaotong.common.Result;
import com.rongxiaotong.service.AuditService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;
import com.rongxiaotong.dto.AuditDecisionDTO;
import com.rongxiaotong.security.RequireRole;
import com.rongxiaotong.security.RoleEnum;


/** Audit控制器 —— 由《概要设计说明书》2.3 分层组件汇总与 3.3 接口设计生成，共 5 个接口。 */
@RestController
@RequireRole({RoleEnum.INVESTOR, RoleEnum.ADMIN})
public class AuditController {

    @Resource
    private AuditService auditService;

    /**
     * 待审列表接口 —— GET /api/audit/pending（对应《概要设计说明书》3.3 接口清单）
     */
    @GetMapping("/api/audit/pending")
    public Result<Object> listAuditPending(@RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(auditService.listAuditPending(query));
    }

    /**
     * 审核详情接口 —— GET /api/audit/{applyId}（对应《概要设计说明书》3.3 接口清单）
     */
    @GetMapping("/api/audit/{applyId}")
    public Result<Object> getAudit(@PathVariable("applyId") Long applyid, @RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(auditService.getAudit(applyid, query));
    }

    /**
     * 风控信息接口 —— GET /api/audit/{applyId}/risk（对应《概要设计说明书》3.3 接口清单）
     */
    @GetMapping("/api/audit/{applyId}/risk")
    public Result<Object> getAuditRisk(@PathVariable("applyId") Long applyid, @RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(auditService.getAuditRisk(applyid, query));
    }

    /**
     * 审核决策提交接口 —— POST /api/audit/{applyId}/decision（对应《概要设计说明书》3.3 接口清单）
     */
    @PostMapping("/api/audit/{applyId}/decision")
    public Result<Object> decision(@PathVariable("applyId") Long applyid, @RequestBody(required = false) AuditDecisionDTO body) {
        return Result.ok(auditService.decision(applyid, body));
    }

    /**
     * 审核记录查询接口 —— GET /api/audit/records（对应《概要设计说明书》3.3 接口清单）
     */
    @GetMapping("/api/audit/records")
    public Result<Object> listAuditRecords(@RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(auditService.listAuditRecords(query));
    }
}
