package com.rongxiaotong.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * JwtUtil 纯单元测试：不启动 Spring、不连数据库。
 * secret / expiration 两个 @Value 字段通过反射直接赋值；
 * 需要构造「签名合法但内容异常」的令牌时，测试里用同样的 HmacSHA256 自行签发。
 */
class JwtUtilTest {

    /** 正好 33 字节，满足 HmacSHA256 的最小密钥长度要求。 */
    private static final String SECRET = "rongxiaotong-test-secret-key-2024";
    private static final String HEADER_JSON = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";
    private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DECODER = Base64.getUrlDecoder();

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", SECRET);
        ReflectionTestUtils.setField(jwtUtil, "expiration", 3600_000L);
    }

    // ==================== 正常签发与解析 ====================

    @Test
    @DisplayName("签发后可解析出用户信息与有效期")
    void generateThenParseShouldKeepClaims() {
        String token = jwtUtil.generate(1001L, "farmer01", 1);

        assertEquals(3, token.split("\\.").length, "JWT 应为三段式");

        JwtUtil.JwtPayload payload = jwtUtil.parse(token);
        assertEquals(1001L, payload.getUserId());
        assertEquals("farmer01", payload.getUsername());
        assertEquals(1, payload.getRole());
        assertTrue(payload.getExpiresAt() > System.currentTimeMillis(), "有效期应在未来");
    }

    @Test
    @DisplayName("令牌头部固定为 HS256 + JWT")
    void headerShouldBeHs256() {
        String token = jwtUtil.generate(1001L, "farmer01", 1);
        String header = new String(DECODER.decode(token.split("\\.")[0]), StandardCharsets.UTF_8);
        assertEquals(HEADER_JSON, header);
    }

    @Test
    @DisplayName("getExpiration 返回配置的有效期")
    void getExpirationShouldReturnConfiguredValue() {
        assertEquals(3600_000L, jwtUtil.getExpiration());
    }

    @Test
    @DisplayName("角色为空时签发仍可解析，role 为 null")
    void generateWithNullRoleShouldKeepNull() {
        String token = jwtUtil.generate(1002L, "expert01", null);

        JwtUtil.JwtPayload payload = jwtUtil.parse(token);
        assertEquals(1002L, payload.getUserId());
        assertEquals("expert01", payload.getUsername());
        assertNull(payload.getRole());
    }

    // ==================== 签名与篡改 ====================

    @Test
    @DisplayName("篡改签名后校验失败")
    void tamperedSignatureShouldBeRejected() {
        String token = jwtUtil.generate(1001L, "farmer01", 1);
        // 改动签名的最后一个字符，模拟客户端伪造令牌
        String tampered = token.substring(0, token.length() - 1)
                + (token.endsWith("A") ? "B" : "A");

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> jwtUtil.parse(tampered));
        assertEquals("令牌签名校验失败", ex.getMessage());
    }

    @Test
    @DisplayName("篡改载荷内容后校验失败")
    void tamperedPayloadShouldBeRejected() {
        String token = jwtUtil.generate(1001L, "farmer01", 1);
        String[] parts = token.split("\\.");
        String otherPayload = encode("{\"sub\":\"hacker\",\"userId\":9999,\"role\":9}");
        // 只换载荷、保留原签名，模拟「越权改角色」
        String forged = parts[0] + "." + otherPayload + "." + parts[2];

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> jwtUtil.parse(forged));
        assertEquals("令牌签名校验失败", ex.getMessage());
    }

    @Test
    @DisplayName("用其他密钥签发的令牌校验失败")
    void tokenSignedByAnotherSecretShouldBeRejected() throws Exception {
        String token = buildToken(
                "{\"sub\":\"farmer01\",\"userId\":1001,\"role\":1,\"exp\":" + futureExp() + "}",
                "another-secret-key-which-is-long-enough-2026");

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> jwtUtil.parse(token));
        assertEquals("令牌签名校验失败", ex.getMessage());
    }

    // ==================== 过期与时间 ====================

    @Test
    @DisplayName("有效期已过的令牌被拒绝")
    void expiredTokenShouldBeRejected() {
        ReflectionTestUtils.setField(jwtUtil, "expiration", -1000L);
        String token = jwtUtil.generate(1001L, "farmer01", 1);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> jwtUtil.parse(token));
        assertEquals("令牌已过期", ex.getMessage());
    }

    @Test
    @DisplayName("载荷缺少 exp 字段按过期处理")
    void tokenWithoutExpShouldBeRejected() throws Exception {
        String token = buildToken("{\"sub\":\"farmer01\",\"userId\":1001,\"role\":1}", SECRET);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> jwtUtil.parse(token));
        assertEquals("令牌已过期", ex.getMessage());
    }

    // ==================== 结构异常 ====================

    @Test
    @DisplayName("非三段式令牌被拒绝")
    void malformedTokenShouldBeRejected() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> jwtUtil.parse("not-a-jwt"));
        assertEquals("令牌格式错误", ex.getMessage());
    }

    @Test
    @DisplayName("空字符串令牌被拒绝")
    void emptyTokenShouldBeRejected() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> jwtUtil.parse(""));
        assertEquals("令牌格式错误", ex.getMessage());
    }

    @Test
    @DisplayName("只有两段的令牌被拒绝")
    void twoSegmentTokenShouldBeRejected() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> jwtUtil.parse("a.b"));
        assertEquals("令牌格式错误", ex.getMessage());
    }

    @Test
    @DisplayName("null 令牌被拒绝")
    void nullTokenShouldBeRejected() {
        assertThrows(IllegalArgumentException.class, () -> jwtUtil.parse(null));
    }

    // ==================== 载荷内容异常（签名合法） ====================

    @Test
    @DisplayName("载荷不是 JSON 时解析失败")
    void nonJsonPayloadShouldFail() throws Exception {
        String token = buildToken("not-json", SECRET);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> jwtUtil.parse(token));
        assertEquals("令牌内容解析失败", ex.getMessage());
        assertNotNull(ex.getCause(), "应保留底层解析异常作为 cause");
    }

    @Test
    @DisplayName("载荷 exp 类型非法时解析失败")
    void wrongExpTypeShouldFail() throws Exception {
        String token = buildToken("{\"sub\":\"farmer01\",\"userId\":1001,\"role\":1,\"exp\":\"明天\"}", SECRET);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> jwtUtil.parse(token));
        assertEquals("令牌内容解析失败", ex.getMessage());
    }

    @Test
    @DisplayName("载荷缺少 userId / role 时返回 null 而不是抛异常")
    void missingUserIdAndRoleShouldBecomeNull() throws Exception {
        String token = buildToken("{\"sub\":\"farmer01\",\"exp\":" + futureExp() + "}", SECRET);

        JwtUtil.JwtPayload payload = jwtUtil.parse(token);
        assertEquals("farmer01", payload.getUsername());
        assertNull(payload.getUserId());
        assertNull(payload.getRole());
    }

    // ==================== 配置防护 ====================

    @Test
    @DisplayName("密钥不足 32 字节时签发直接报错")
    void shortSecretShouldFailFast() {
        ReflectionTestUtils.setField(jwtUtil, "secret", "short");
        assertThrows(IllegalStateException.class,
                () -> jwtUtil.generate(1001L, "farmer01", 1),
                "密钥不足 32 字节时应直接报错，避免弱签名");
    }

    @Test
    @DisplayName("密钥不足 32 字节时校验同样报错")
    void shortSecretShouldFailFastOnParse() {
        String validToken = jwtUtil.generate(1001L, "farmer01", 1);
        ReflectionTestUtils.setField(jwtUtil, "secret", "short");

        assertThrows(IllegalStateException.class, () -> jwtUtil.parse(validToken));
    }

    // ==================== 辅助方法 ====================

    /** 用指定密钥按 HS256 自签一个令牌，便于构造「签名对、内容怪」的用例。 */
    private String buildToken(String payloadJson, String secret) throws Exception {
        String unsigned = encode(HEADER_JSON) + "." + encode(payloadJson);
        return unsigned + "." + sign(unsigned, secret);
    }

    private String sign(String unsigned, String secret) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return ENCODER.encodeToString(mac.doFinal(unsigned.getBytes(StandardCharsets.UTF_8)));
    }

    private String encode(String json) {
        return ENCODER.encodeToString(json.getBytes(StandardCharsets.UTF_8));
    }

    private long futureExp() {
        return System.currentTimeMillis() + 3600_000L;
    }
}