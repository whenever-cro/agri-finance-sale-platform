package com.rongxiaotong.service.impl;

import com.rongxiaotong.common.BusinessException;
import com.rongxiaotong.common.ResultCode;
import com.rongxiaotong.mapper.GoodsMapper;
import com.rongxiaotong.service.GoodsService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;
import com.rongxiaotong.dto.GoodsDTO;

/** Goods服务 默认骨架实现：业务方法标记 TODO，待逐模块补全。 */
@Service
public class GoodsServiceImpl implements GoodsService {

    @Resource
    private GoodsMapper goodsMapper;

    @Override
    public Object goods(GoodsDTO body) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 GoodsMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【商品发布接口】待实现");
    }

    @Override
    public Object updateGoods(Long id, Map<String, Object> body) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 GoodsMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【商品编辑接口】待实现");
    }

    @Override
    public Object updateGoodsStatus(Long id, Map<String, Object> body) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 GoodsMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【商品上下架接口】待实现");
    }

    @Override
    public Object listGoods(Map<String, Object> query) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 GoodsMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【商品列表接口】待实现");
    }

    @Override
    public Object listGoodsSearch(Map<String, Object> query) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 GoodsMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【商品搜索接口】待实现");
    }

    @Override
    public Object getGoods(Long id, Map<String, Object> query) {
        // TODO 按《详细设计报告》实现业务逻辑；可注入 GoodsMapper 完成持久化
        throw new BusinessException(ResultCode.NOT_IMPLEMENTED, "【商品详情接口】待实现");
    }
}
