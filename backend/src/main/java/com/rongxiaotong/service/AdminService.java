package com.rongxiaotong.service;

import java.util.Map;

/** Admin服务 —— 业务逻辑层，方法由《概要设计说明书》3.3 接口清单生成。 */
public interface AdminService {

    /** 用户管理接口 —— GET /api/admin/users */
    Object listAdminUsers(Map<String, Object> query);

    /** 用户管理接口 —— PUT /api/admin/users/{id}/status */
    Object updateUsersStatus(Long id, Map<String, Object> body);

    /** 商品管理接口 —— GET /api/admin/goods */
    Object listAdminGoods(Map<String, Object> query);

    /** 商品管理接口 —— PUT /api/admin/goods/{id}/takedown */
    Object updateGoodsTakedown(Long id, Map<String, Object> body);

    /** 融资订单监控接口 —— GET /api/admin/finance */
    Object listAdminFinance(Map<String, Object> query);

    /** 合作方审核接口 —— GET /api/admin/partners */
    Object listAdminPartners(Map<String, Object> query);

    /** 合作方审核接口 —— PUT /api/admin/partners/{id}/audit */
    Object updatePartnersAudit(Long id, Map<String, Object> body);

    /** 数据统计接口 —— GET /api/admin/stats */
    Object listAdminStats(Map<String, Object> query);

    /** 实名认证审核列表 —— GET /api/admin/verify */
    Object listAdminVerify(Map<String, Object> query);

    /** 实名认证审核 —— PUT /api/admin/verify/{id} */
    Object updateVerifyAudit(Long id, Map<String, Object> body);

    /** 专家管理列表 —— GET /api/admin/experts */
    Object listAdminExperts(Map<String, Object> query);

    /** 专家启用 / 停用 —— PUT /api/admin/experts/{id}/status */
    Object updateExpertStatus(Long id, Map<String, Object> body);
}
