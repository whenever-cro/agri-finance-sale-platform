package com.rongxiaotong.service;

import java.util.Map;
import com.rongxiaotong.dto.GoodsDTO;

/** Goods服务 —— 业务逻辑层，方法由《概要设计说明书》3.3 接口清单生成。 */
public interface GoodsService {

    /** 商品发布接口 —— POST /api/goods */
    Object goods(GoodsDTO body);

    /** 商品编辑接口 —— PUT /api/goods/{id} */
    Object updateGoods(Long id, Map<String, Object> body);

    /** 商品上下架接口 —— PUT /api/goods/{id}/status */
    Object updateGoodsStatus(Long id, Map<String, Object> body);

    /** 商品列表接口 —— GET /api/goods */
    Object listGoods(Map<String, Object> query);

    /** 商品搜索接口 —— GET /api/goods/search */
    Object listGoodsSearch(Map<String, Object> query);

    /** 商品详情接口 —— GET /api/goods/{id} */
    Object getGoods(Long id, Map<String, Object> query);

    /** 我的商品列表（含已下架）—— GET /api/goods/mine */
    Object listMyGoods(Map<String, Object> query);

    /** 商品删除接口 —— DELETE /api/goods/{id} */
    Object deleteGoods(Long id);
}
