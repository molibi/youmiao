package com.youmiao.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

/**
 * JWT 工具类（jjwt 0.12.x 写法）
 * <p>
 * 与课程里 0.9.1 的区别：
 * 1. setClaims/setExpiration 改成 claims/expiration 这类不带 set 前缀的链式方法
 * 2. signWith(算法, key) 改成 signWith(SecretKey, 算法)
 * 3. parser() 必须先 build()，再 parseSignedClaims()
 * 4. HS256 要求密钥不小于 256 位（32 字节），所以 yml 里的 secret-key 不能再用 "itcast" 这种短串
 */
public class JwtUtil {

    /**
     * 生成jwt
     * 使用Hs256算法, 私匙使用固定秘钥
     *
     * @param secretKey jwt秘钥
     * @param ttlMillis jwt过期时间(毫秒)
     * @param claims    设置的信息
     * @return
     */
    public static String createJWT(String secretKey, long ttlMillis, Map<String, Object> claims) {
        // 生成JWT的时间
        long expMillis = System.currentTimeMillis() + ttlMillis;
        Date exp = new Date(expMillis);

        return Jwts.builder()
                // 私有声明
                .claims(claims)
                // 设置签名使用的秘钥，算法由 key 长度自动推导
                .signWith(toKey(secretKey), Jwts.SIG.HS256)
                // 设置过期时间
                .expiration(exp)
                .compact();
    }

    /**
     * Token解密
     *
     * @param secretKey jwt秘钥 此秘钥一定要保留好在服务端, 不能暴露出去, 否则sign就可以被伪造
     * @param token     加密后的token
     * @return
     */
    public static Claims parseJWT(String secretKey, String token) {
        return Jwts.parser()
                // 校验签名的秘钥
                .verifyWith(toKey(secretKey))
                .build()
                // 解析并校验
                .parseSignedClaims(token)
                .getPayload();
    }

    private static SecretKey toKey(String secretKey) {
        return Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
    }

}
