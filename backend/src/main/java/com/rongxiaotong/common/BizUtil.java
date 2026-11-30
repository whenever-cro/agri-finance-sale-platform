package com.rongxiaotong.common;

import com.rongxiaotong.security.UserContext;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * 业务实现公共工具：登录/角色校验、参数读取、内存分页与视图构造。
 * 课程项目数据量小，列表统一采用「selectAll + 内存过滤分页」，避免大量动态 SQL。
 */
public final class BizUtil {

    private BizUtil() {
    }

    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static Long uid() {
        return UserContext.getUserId();
    }

    public static Integer role() {
        return UserContext.getRole();
    }

    public static boolean isAdmin() {
        Integer r = role();
        return r != null && r == 9;
    }

    public static long requireLogin() {
        Long id = uid();
        if (id == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "请先登录");
        }
        return id;
    }

    public static void requireRole(int... roles) {
        Integer r = role();
        if (r == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "请先登录");
        }
        for (int x : roles) {
            if (x == r) {
                return;
            }
        }
        throw new BusinessException(ResultCode.FORBIDDEN, "当前角色无权执行该操作");
    }

    public static String str(Map<String, Object> q, String k) {
        return QueryUtil.str(q, k);
    }

    public static Integer integer(Map<String, Object> q, String k) {
        return QueryUtil.integer(q, k, null);
    }

    public static Integer integer(Map<String, Object> q, String k, Integer def) {
        return QueryUtil.integer(q, k, def);
    }

    public static Long longVal(Map<String, Object> q, String k) {
        Object v = q == null ? null : q.get(k);
        if (v == null) {
            return null;
        }
        try {
            return v instanceof Number ? ((Number) v).longValue() : Long.valueOf(String.valueOf(v).trim());
        } catch (Exception e) {
            return null;
        }
    }

    public static BigDecimal decimal(Map<String, Object> q, String k) {
        Object v = q == null ? null : q.get(k);
        if (v == null) {
            return null;
        }
        try {
            return v instanceof BigDecimal ? (BigDecimal) v : new BigDecimal(String.valueOf(v).trim());
        } catch (Exception e) {
            return null;
        }
    }

    public static LocalDate date(Map<String, Object> q, String k) {
        String s = str(q, k);
        if (s == null) {
            return null;
        }
        try {
            String d = s.length() > 10 ? s.substring(0, 10) : s;
            return LocalDate.parse(d);
        } catch (Exception e) {
            return null;
        }
    }

    public static LocalDateTime dateTime(Map<String, Object> q, String k) {
        String s = str(q, k);
        if (s == null) {
            return null;
        }
        try {
            String t = s.replace('T', ' ');
            if (t.length() > 19) {
                t = t.substring(0, 19);
            }
            return LocalDateTime.parse(t, DT);
        } catch (Exception e) {
            return null;
        }
    }

    public static String ts(LocalDateTime t) {
        return t == null ? null : t.format(DT);
    }

    public static String ds(LocalDate d) {
        return d == null ? null : d.toString();
    }

    /** 按 key,value,key,value... 构造有序 Map。 */
    public static Map<String, Object> m(Object... kv) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i + 1 < kv.length; i += 2) {
            map.put(String.valueOf(kv[i]), kv[i + 1]);
        }
        return map;
    }

    /** 内存分页 + 视图映射。 */
    public static <T> PageResult<Map<String, Object>> page(List<T> all, Map<String, Object> q,
                                                           Function<T, Map<String, Object>> mapper) {
        int p = QueryUtil.page(q);
        int s = QueryUtil.size(q);
        long total = all == null ? 0 : all.size();
        int from = Math.min((p - 1) * s, (int) total);
        int to = Math.min(from + s, (int) total);
        List<Map<String, Object>> rows = new ArrayList<>();
        if (all != null) {
            for (T t : all.subList(from, to)) {
                rows.add(mapper.apply(t));
            }
        }
        return PageResult.of(rows, total, p, s);
    }

    public static <T> List<T> filter(List<T> src, Predicate<T> p) {
        List<T> out = new ArrayList<>();
        if (src != null) {
            for (T t : src) {
                if (p.test(t)) {
                    out.add(t);
                }
            }
        }
        return out;
    }

    public static String nvl(String s, String def) {
        return s == null || s.isEmpty() ? def : s;
    }

    public static BigDecimal nvl(BigDecimal b) {
        return b == null ? BigDecimal.ZERO : b;
    }

    public static int nvl(Integer i, int def) {
        return i == null ? def : i;
    }

    public static boolean eq(Long a, Long b) {
        return a != null && a.equals(b);
    }

    public static boolean eq(Integer a, int b) {
        return a != null && a == b;
    }

    public static String plusOne(String s) {
        try {
            return String.valueOf(Integer.parseInt(s == null ? "0" : s) + 1);
        } catch (Exception e) {
            return "1";
        }
    }
}
