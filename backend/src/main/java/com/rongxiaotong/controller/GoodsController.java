package com.rongxiaotong.controller;

import com.rongxiaotong.common.Result;
import com.rongxiaotong.service.GoodsService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;
import com.rongxiaotong.dto.GoodsDTO;
import com.rongxiaotong.security.RequireRole;
import com.rongxiaotong.security.RoleEnum;


/** Goods控制器 —— 由《概要设计说明书》2.3 分层组件汇总与 3.3 接口设计生成，共 6 个接口。 */
@RestController
public class GoodsController {

    @Resource
    private GoodsService goodsService;

    /**
     * 商品发布接口 —— POST /api/goods（对应《概要设计说明书》3.3 接口清单）
     */
    @RequireRole({RoleEnum.FARMER})
    @PostMapping("/api/goods")
    public Result<Object> goods(@RequestBody(required = false) GoodsDTO body) {
        return Result.ok(goodsService.goods(body));
    }

    /**
     * 商品编辑接口 —— PUT /api/goods/{id}（对应《概要设计说明书》3.3 接口清单）
     */
    @RequireRole({RoleEnum.FARMER})
    @PutMapping("/api/goods/{id}")
    public Result<Object> updateGoods(@PathVariable("id") Long id, @RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(goodsService.updateGoods(id, body));
    }

    /**
     * 商品上下架接口 —— PUT /api/goods/{id}/status（对应《概要设计说明书》3.3 接口清单）
     */
    @RequireRole({RoleEnum.FARMER})
    @PutMapping("/api/goods/{id}/status")
    public Result<Object> updateGoodsStatus(@PathVariable("id") Long id, @RequestBody(required = false) Map<String, Object> body) {
        return Result.ok(goodsService.updateGoodsStatus(id, body));
    }

    /**
     * 商品列表接口 —— GET /api/goods（对应《概要设计说明书》3.3 接口清单）
     */
    @GetMapping("/api/goods")
    public Result<Object> listGoods(@RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(goodsService.listGoods(query));
    }

    /**
     * 商品搜索接口 —— GET /api/goods/search（对应《概要设计说明书》3.3 接口清单）
     */
    @GetMapping("/api/goods/search")
    public Result<Object> listGoodsSearch(@RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(goodsService.listGoodsSearch(query));
    }

    /**
     * 商品详情接口 —— GET /api/goods/{id}（对应《概要设计说明书》3.3 接口清单）
     */
    @GetMapping("/api/goods/{id}")
    public Result<Object> getGoods(@PathVariable("id") Long id, @RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(goodsService.getGoods(id, query));
    }

    /** 我的商品列表（含已下架 / 违规下架）—— GET /api/goods/mine */
    @RequireRole({RoleEnum.FARMER})
    @GetMapping("/api/goods/mine")
    public Result<Object> listMyGoods(@RequestParam(required = false) Map<String, Object> query) {
        return Result.ok(goodsService.listMyGoods(query));
    }

    /** 商品删除接口 —— DELETE /api/goods/{id}（农户本人或管理员） */
    @DeleteMapping("/api/goods/{id}")
    public Result<Object> deleteGoods(@PathVariable("id") Long id) {
        return Result.ok(goodsService.deleteGoods(id));
    }
}
