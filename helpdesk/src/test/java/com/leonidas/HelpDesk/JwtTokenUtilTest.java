package com.leonidas.HelpDesk;

import com.leonidas.HelpDesk.api.security.jwt.JwtTokenUtil;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

class JwtTokenUtilTest {
    private final SecretKey key = Jwts.SIG.HS256.key().build();
    private final JwtTokenUtil tokens = new JwtTokenUtil(Base64.getEncoder().encodeToString(key.getEncoded()));

    @Test
    void issuesDistinctSevenDayTokensForBothHeaderFormats() {
        var user = User.withUsername("test@example.com").password("unused").roles("CUSTOMER").build();
        String token = tokens.generateToken(user);
        var claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();

        assertThat(Duration.between(claims.getIssuedAt().toInstant(), claims.getExpiration().toInstant()))
                .isEqualTo(Duration.ofDays(7));
        assertThat(tokens.getUsernameFromToken(token)).isEqualTo(user.getUsername());
        assertThat(tokens.getUsernameFromToken("Bearer " + token)).isEqualTo(user.getUsername());
        assertThat(tokens.generateToken(user)).isNotEqualTo(token);
    }

    @Test
    void rejectsInvalidExpiredAndUnboundedTokens() {
        var future = Date.from(Instant.now().plusSeconds(3600));
        var past = Date.from(Instant.now().minusSeconds(60));
        var oldKey = Jwts.SIG.HS256.key().build();
        String old = Jwts.builder().subject("user").expiration(future).signWith(oldKey).compact();
        String expired = Jwts.builder().subject("user").expiration(past).signWith(key).compact();
        String unbounded = Jwts.builder().subject("user").signWith(key).compact();
        String anonymous = Jwts.builder().expiration(future).signWith(key).compact();

        for (String header : new String[]{null, "", "Bearer ", "invalid", old, expired, unbounded, anonymous}) {
            assertThat(tokens.getUsernameFromToken(header)).isNull();
        }
    }
}
