package com.rongxiaotong;

import com.rongxiaotong.common.Result;
import com.rongxiaotong.common.ResultCode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/** 不加载 Spring 上下文的纯单元测试，mvn test 无需数据库即可通过。 */
class ResultTest {

    @Test
    void okShouldCarryData() {
        Result<String> r = Result.ok("融销通");
        assertEquals(ResultCode.SUCCESS.getCode(), r.getCode());
        assertEquals("融销通", r.getData());
    }

    @Test
    void failShouldCarryCode() {
        Result<Void> r = Result.fail(ResultCode.NOT_IMPLEMENTED);
        assertEquals(501, r.getCode());
        assertNull(r.getData());
    }
}
