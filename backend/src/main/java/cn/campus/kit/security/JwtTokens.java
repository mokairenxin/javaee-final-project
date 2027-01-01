package cn.campus.kit.security;

import cn.campus.kit.common.BizException;
import cn.campus.kit.entity.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** 默认使用本次启动生成的临时密钥；多实例部署时从环境注入共享密钥。 */
@Component
public class JwtTokens {
    private final SecretKey key;

    public JwtTokens(@Value("${kit.jwt-secret}") String secret) {
        key = secret.isBlank() ? Jwts.SIG.HS256.key().build()
            : Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String issue(User user) {
        Instant now = Instant.now();
        return Jwts.builder().issuer("campus-kit").subject(Long.toString(user.id()))
            .id(UUID.randomUUID().toString()).claim("version", user.tokenVersion())
            .issuedAt(Date.from(now)).expiration(Date.from(now.plus(8, ChronoUnit.HOURS)))
            .signWith(key).compact();
    }

    public Identity parse(String header) {
        if (header == null || !header.startsWith("Bearer ")) throw new BizException(401, "请先登录");
        try {
            Claims payload = Jwts.parser().verifyWith(key).requireIssuer("campus-kit").build()
                .parseSignedClaims(header.substring(7)).getPayload();
            return new Identity(Long.parseLong(payload.getSubject()), payload.get("version", Integer.class));
        } catch (JwtException | IllegalArgumentException | NullPointerException ex) {
            throw new BizException(401, "登录已过期或凭证无效");
        }
    }

    public record Identity(long id, int version) {}
}
