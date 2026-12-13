package com.carddemo.security;

import com.carddemo.config.CardDemoProperties;
import com.carddemo.domain.UserSecurity;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;

/** Issues and verifies the JWT that replaces the CICS COMMAREA user context (CDEMO-USER-ID / CDEMO-USER-TYPE). */
@Service
public class JwtService {

    private final SecretKey key;
    private final long expirationMinutes;

    public JwtService(CardDemoProperties properties) {
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(properties.security().jwtSecret()));
        this.expirationMinutes = properties.security().jwtExpirationMinutes();
    }

    public String issue(UserSecurity user) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(user.getUsrId())
                .claim("type", user.getUsrType())
                .claim("firstName", user.getFirstName())
                .claim("lastName", user.getLastName())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(expirationMinutes * 60)))
                .signWith(key)
                .compact();
    }

    public CurrentUser parse(String token) {
        Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
        return new CurrentUser(claims.getSubject(), claims.get("type", String.class),
                claims.get("firstName", String.class), claims.get("lastName", String.class));
    }

    public long getExpirationSeconds() {
        return expirationMinutes * 60;
    }
}
