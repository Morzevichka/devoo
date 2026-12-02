package ru.morzevichka.devoo.security.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.morzevichka.devoo.model.User;
import ru.morzevichka.devoo.model.UserRole;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

@Component
@RequiredArgsConstructor
public class JwtProvider {

    private final JwtProperties properties;

    private SecretKey key;

    @PostConstruct
    void setKey() {
        byte[] keyBytes = Decoders.BASE64.decode(properties.getSecretKey());
        this.key = Keys.hmacShaKeyFor(keyBytes);
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public UUID extractUuid(String token) {
        return extractClaim(token, claims -> UUID.fromString(claims.get("uid").toString()));
    }

    public UserRole extractRole(String token) {
        return extractClaim(token, claims -> UserRole.valueOf(claims.get("role").toString()));
    }

    public JwtTokenType extractTokenType(String token) {
        return extractClaim(token, claims -> JwtTokenType.valueOf(claims.get("type").toString()));
    }

    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) throws JwtException {
        return Jwts
                .parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String generateToken(User user) {
        HashMap<String, Object> extraClaims = new HashMap<>();
        extraClaims.put("uid", user.getId());
        extraClaims.put("role", user.getRole().name());
        return generateToken(extraClaims, user.getEmail());
    }

    private String generateToken(Map<String, Object> extraClaims, String username) {
        return buildToken(extraClaims, username, properties.getAccessExpiration(), JwtTokenType.ACCESS);
    }

    public String generateRefreshToken(String username) {
        return buildToken(new HashMap<>(), username, properties.getRefreshExpiration(), JwtTokenType.REFRESH);
    }

    private String buildToken(Map<String, Object> extraClaims, String username, Long expiration, JwtTokenType type) {
        extraClaims.put("type", type);

        return Jwts
                .builder()
                .header()
                .add("typ", "JWT")
                .and()
                .claims(extraClaims)
                .subject(username)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }

    public void isTokenValid(String token) {
        if (!extractTokenType(token).equals(JwtTokenType.ACCESS)) {
            throw new JwtException("Invalid JWT Token");
        }
    }

    public void isRefreshTokenValid(String token) {
        if (!extractTokenType(token).equals(JwtTokenType.REFRESH)) {
            throw new JwtException("Invalid JWT Token");
        }
    }
}

