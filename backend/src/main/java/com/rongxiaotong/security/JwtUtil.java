package com.rongxiaotong.security;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * JWT 签发与校验（HS256，JDK 原生实现，零第三方依赖）。
 * 结构：base64url(header).base64url(payload).base64url(HmacSHA256(unsigned))。
 */
@Component
public class JwtUtil {

    private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DECODER = Base64.getUrlDecoder();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${rongxiaotong.jwt.secret}")
    private String secret;

    @Value("${rongxiaotong.jwt.expiration:86400000}")
    private long expiration;

    public String generate(Long userId, String username, Integer role) {
        Map<String, Object> header = new LinkedHashMap<>();
        header.put("alg", "HS256");
        header.put("typ", "JWT");
        Map<String, Object> payload = new LinkedHashMap<>();
        long now = System.currentTimeMillis();
        payload.put("sub", username);
        payload.put("userId", userId);
        payload.put("role", role);
        payload.put("iat", now);
        payload.put("exp", now + expiration);
        String unsigned = encode(header) + "." + encode(payload);
        return unsigned + "." + ENCODER.encodeToString(hmac(unsigned));
    }

    public JwtPayload parse(String token) {
        if (token == null || token.split("\\.").length != 3) {
            throw new IllegalArgumentException("令牌格式错误");
        }
        String[] parts = token.split("\\.");
        String unsigned = parts[0] + "." + parts[1];
        if (!MessageDigest.isEqual(hmac(unsigned), DECODER.decode(parts[2]))) {
            throw new IllegalArgumentException("令牌签名校验失败");
        }
        try {
            Map<String, Object> claims = objectMapper.readValue(
                    DECODER.decode(parts[1]), new TypeReference<Map<String, Object>>() { });
            Number exp = (Number) claims.get("exp");
            if (exp == null || exp.longValue() < System.currentTimeMillis()) {
                throw new IllegalArgumentException("令牌已过期");
            }
            Number uid = (Number) claims.get("userId");
            Number role = (Number) claims.get("role");
            return new JwtPayload(
                    uid == null ? null : uid.longValue(),
                    (String) claims.get("sub"),
                    role == null ? null : role.intValue(),
                    exp.longValue());
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalArgumentException("令牌内容解析失败", e);
        }
    }

    public long getExpiration() {
        return expiration;
    }

    private String encode(Map<String, Object> map) {
        try {
            return ENCODER.encodeToString(objectMapper.writeValueAsBytes(map));
        } catch (Exception e) {
            throw new IllegalStateException("JWT 编码失败", e);
        }
    }

    private byte[] hmac(String data) {
        byte[] key = secret.getBytes(StandardCharsets.UTF_8);
        if (key.length < 32) {
            throw new IllegalStateException("JWT 密钥长度不足 32 字节，请修改 rongxiaotong.jwt.secret");
        }
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(key, "HmacSHA256"));
            return mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new IllegalStateException("JWT 签名失败", e);
        }
    }

    /** 解析后的载荷。 */
    public static class JwtPayload {
        private final Long userId;
        private final String username;
        private final Integer role;
        private final long expiresAt;

        JwtPayload(Long userId, String username, Integer role, long expiresAt) {
            this.userId = userId;
            this.username = username;
            this.role = role;
            this.expiresAt = expiresAt;
        }

        public Long getUserId() { return userId; }
        public String getUsername() { return username; }
        public Integer getRole() { return role; }
        public long getExpiresAt() { return expiresAt; }
    }
}
