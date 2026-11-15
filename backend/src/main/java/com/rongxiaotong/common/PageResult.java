package com.rongxiaotong.common;

import lombok.Data;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/** 分页结果包装（商品列表、订单列表、知识列表等通用）。 */
@Data
public class PageResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<T> list = Collections.emptyList();
    private long total;
    private int page = 1;
    private int size = 10;

    public static <T> PageResult<T> of(List<T> list, long total, int page, int size) {
        PageResult<T> r = new PageResult<>();
        r.setList(list == null ? Collections.emptyList() : list);
        r.setTotal(total);
        r.setPage(page);
        r.setSize(size);
        return r;
    }
}
