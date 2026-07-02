package com.aicourse.common.util;

import com.aicourse.common.exception.BusinessException;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

/**
 * JWT 工具类
 * <p>
 * Token 结构：Header.Payload.Signature
 * Payload 中仅存 userId（sub 字段），避免敏感信息泄露
 */
@Slf4j
@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration;

    private Key signingKey;

    @PostConstruct
    public void init() {
        // 确保 key 长度满足 HMAC-SHA256 要求（至少 256 位）
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
    }

/**
     * 生成带角色的 Token（用于管理员登录）
     *
     * @param id   管理员 ID
     * @param role 角色标识，如 "admin"
     */
    public String generateToken(Long id, String role) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);

        return Jwts.builder()
                .setSubject(String.valueOf(id))
                .claim("role", role)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(signingKey, SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * 解析管理员 Token，校验 role=admin
     * 非管理员 token 或 role 不匹配时抛出 403
     */
    public Long parseAdminId(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(signingKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            String role = claims.get("role", String.class);
            if (!"admin".equals(role)) {
                throw new BusinessException(403, "无管理员权限");
            }
            return Long.parseLong(claims.getSubject());
        } catch (BusinessException e) {
            throw e;
        } catch (ExpiredJwtException e) {
            log.warn("[JWT-Admin] Token 已过期");
            throw new BusinessException(401, "管理员登录已过期，请重新登录");
        } catch (JwtException | IllegalArgumentException e) {
            log.warn("[JWT-Admin] Token 无效: {}", e.getMessage());
            throw new BusinessException(401, "Token 无效，请重新登录");
        }
    }

    /**
     * 生成 Token（原有用户方法，保持向后兼容）
     */
    public String generateToken(Long userId) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);

        return Jwts.builder()
                .setSubject(String.valueOf(userId))
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(signingKey, SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * 从 Token 中解析 userId
     * Token 无效或过期时抛出 BusinessException(401)
     *
     * @param token JWT Token（不含 "Bearer " 前缀）
     * @return userId
     */
    public Long parseUserId(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(signingKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            return Long.parseLong(claims.getSubject());
        } catch (ExpiredJwtException e) {
            log.warn("[JWT] Token 已过期");
            throw new BusinessException(401, "登录已过期，请重新登录");
        } catch (JwtException | IllegalArgumentException e) {
            log.warn("[JWT] Token 无效: {}", e.getMessage());
            throw new BusinessException(401, "Token 无效，请重新登录");
        }
    }

    /**
     * 校验 Token 是否有效（不抛异常版本，用于预检查）
     */
    public boolean isValid(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(signingKey).build().parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
}
