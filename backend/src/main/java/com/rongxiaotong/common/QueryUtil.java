package com.rongxiaotong.common;

import java.util.Map;

/** 请求参数（Map）读取工具：分页、字符串、整数，统一做空值与范围兜底。 */
public final class QueryUtil {

    private QueryUtil() {
    }

    public static String str(Map<String, Object> q, String key) {
        if (q == null) {
            return null;
        }
        Object v = q.get(key);
        if (v == null) {
            return null;
        }
        String s = String.valueOf(v).trim();
        return s.isEmpty() ? null : s;
    }

    public static Integer integer(Map<String, Object> q, String key, Integer def) {
        if (q == null) {
            return def;
        }
        Object v = q.get(key);
        if (v == null) {
            return def;
        }
        try {
            if (v instanceof Number) {
                return ((Number) v).intValue();
            }
            String s = String.valueOf(v).trim();
            return s.isEmpty() ? def : Integer.valueOf(s);
        } catch (Exception e) {
            return def;
        }
    }

    public static int page(Map<String, Object> q) {
        Integer p = integer(q, "page", 1);
        return p == null || p < 1 ? 1 : p;
    }

    public static int size(Map<String, Object> q) {
        Integer s = integer(q, "size", 10);
        if (s == null || s < 1) {
            return 10;
        }
        return s > 50 ? 50 : s;
    }

    public static String trim(String s) {
        return s == null ? null : s.trim();
    }
}
