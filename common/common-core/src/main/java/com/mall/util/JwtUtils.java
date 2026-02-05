package com.mall.util;

import com.alibaba.fastjson2.JSONObject;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.Setter;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

@Setter
public class JwtUtils {
    // 默认7天过期
    private static long expire = 7 * 24 * 60 * 60 * 1000;
    // 密钥
    private static String secret = "Ek3g9aVm5pJ1dQ4fH7bY2nW8lT0xR5cS3oU1Ek3g9aVm5pJ1dQ4fH7bY2nW8lT0xR5cS3oU1";

    // 生成安全的 SecretKey
    private static SecretKey getSigningKey() {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    // 生成token - 使用Map传递claims
    public static String generateToken(Map<String, Object> claims) {
        return generateToken(claims, expire);
    }

    // 生成token - 支持自定义过期时间
    public static String generateToken(Map<String, Object> claims, long customExpire) {
        Date now = new Date();
        Date expireDate = new Date(now.getTime() + customExpire);

        return Jwts.builder()
                .header().type("JWT").and()  // 新的header设置方式
                .claims(claims)              // 新的claims设置方式
                .issuedAt(now)               // 新的issuedAt设置方式
                .expiration(expireDate)      // 新的expiration设置方式
                .signWith(getSigningKey(), Jwts.SIG.HS512) // 新的签名方式
                .compact();
    }

    // 生成token - 使用键值对参数（更灵活的调用方式）
    public static String generateToken(String subject, Map<String, Object> claims) {
        Date now = new Date();
        Date expireDate = new Date(now.getTime() + expire);

        return Jwts.builder()
                .header().type("JWT").and()
                .subject(subject)            // 新的subject设置方式
                .claims(claims)              // 新的claims设置方式
                .issuedAt(now)
                .expiration(expireDate)
                .signWith(getSigningKey(), Jwts.SIG.HS512)
                .compact();
    }

    // 解析token并获取所有claims - 0.12.x 新API
    public static Claims parseToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(getSigningKey())  // 新的验证方式
                    .build()
                    .parseSignedClaims(token)     // 新的解析方法
                    .getPayload();
        } catch (Exception e) {
            // 处理解析异常，例如token无效或签名不匹配
            e.fillInStackTrace();
            return null;
        }
    }

    /**
     * 把 token 中的整个载荷解析成指定类型
     *
     * @param token  JWT 字符串
     * @param clazz  要转换的目标类
     * @param <T>    目标类型
     * @return 转换后的对象；解析失败或转换失败返回 null
     */
    public static <T> T parseTokenToBean(String token, Class<T> clazz) {
        try {
            Claims claims = parseToken(token);
            if (claims == null) {
                return null;
            }
            // 先转成 JSON 字符串，再转成目标对象
            return JSONObject.parseObject(JSONObject.toJSONString(claims), clazz);
        } catch (Exception e) {
            // 记录日志或打印
            e.fillInStackTrace();
            return null;
        }
    }

    // 解析token并获取指定key的值
    public static <T> T getClaimFromToken(String token, String claimKey, Class<T> clazz) {
        Claims claims = parseToken(token);
        if (claims != null) {
            return claims.get(claimKey, clazz);
        }
        return null;
    }

    // 验证token是否有效
    public static boolean validateToken(String token) {
        try {
            Claims claims = parseToken(token);
            return claims != null && !isTokenExpired(token);
        } catch (Exception e) {
            return false;
        }
    }

    // 检查token是否过期
    public static boolean isTokenExpired(String token) {
        Claims claims = parseToken(token);
        if (claims != null) {
            return claims.getExpiration().before(new Date());
        }
        return true;
    }

    // 获取token剩余有效时间（毫秒）
    public static long getRemainingTime(String token) {
        Claims claims = parseToken(token);
        if (claims != null) {
            Date expiration = claims.getExpiration();
            return expiration.getTime() - System.currentTimeMillis();
        }
        return 0;
    }
}
