package ma.enset.incidents.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import ma.enset.incidents.account.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.time.Clock;
import java.time.Instant;
import java.util.*;

@Component
public class Tokens {
    static final String ISSUER = "incident-desk";
    private final SecretKey key;
    private final long lifetime;
    private final Clock clock;
    private final JwtParser parser;

    public Tokens(@Value("${app.jwt-secret}") String secret,
                  @Value("${app.token-seconds}") long lifetime, Clock clock) {
        if (lifetime < 1) throw new IllegalArgumentException("Durée du JWT invalide");
        key = secret.isBlank() ? Jwts.SIG.HS256.key().build()
                : Keys.hmacShaKeyFor(Base64.getDecoder().decode(secret));
        this.lifetime = lifetime;
        this.clock = clock;
        parser = Jwts.parser().verifyWith(key).requireIssuer(ISSUER)
                .clock(() -> Date.from(clock.instant())).build();
    }

    public String issue(User user) {
        Instant now = clock.instant();
        return Jwts.builder().issuer(ISSUER).subject(user.getEmail())
                .claim("uid", user.getId()).claim("role", user.getRole().name())
                .claim("ver", user.getTokenVersion()).issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(lifetime)))
                .signWith(key, Jwts.SIG.HS256).compact();
    }

    Claims verify(String token) {
        Jws<Claims> jwt = parser.parseSignedClaims(token);
        if (!"HS256".equals(jwt.getHeader().getAlgorithm()))
            throw new UnsupportedJwtException("Algorithme non accepté");
        return jwt.getPayload();
    }
}
