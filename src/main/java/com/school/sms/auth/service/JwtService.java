package com.school.sms.auth.service;

import com.school.sms.auth.entity.RefreshToken;
import com.school.sms.auth.repository.RefreshTokenRepository;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import lombok.RequiredArgsConstructor;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.time.Instant;
import java.util.Date;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class JwtService {
    private final RefreshTokenRepository refreshTokenRepository;
    private static final String secretKey="sms-secret-key-1234567890-123456789";

    private static final long expiration=24*60*60*1000;

    private static final Key jwtKey= Keys.hmacShaKeyFor(secretKey.getBytes());

    private static  final String refreshSecretKey="mysupersecretkeymysupersecretkey123";
    private static final long refreshExpiration=24*60*60*1000*14;
    private static final Key refreshKey=Keys.hmacShaKeyFor(refreshSecretKey.getBytes());


    public String generateAccessToken(String email, String role, Long instituteId) {
        return Jwts.builder()
                .setSubject(email)
                .claim("role", role)
                .claim("instituteId", instituteId)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(jwtKey, SignatureAlgorithm.HS256)
                .compact();
    }

    public String generateRefreshToken(String email, String jti) {
        return Jwts.builder()
                .setSubject(email)
                .setId(jti)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + refreshExpiration))
                .signWith(refreshKey, SignatureAlgorithm.HS256)
                .compact();
    }


    public static Cookie generateRefreshCookie(String refreshToken) {
        Cookie cookie = new Cookie("refreshToken", refreshToken);
        cookie.setHttpOnly(true);
        cookie.setSecure(false); // true in prod
        cookie.setPath("/auth/refresh");
        cookie.setMaxAge((int) (refreshExpiration / 1000));
        return cookie;
    }

    public  String extractEmail(String token){
        return Jwts.parserBuilder()
                .setSigningKey(jwtKey)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    public String extractRole(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(jwtKey)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .get("role", String.class);
    }

    public String extractEmailFromRefresh(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(refreshKey)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    public String extractJti(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(refreshKey)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getId();
    }

    public Long extractInstituteId(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(jwtKey)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .get("instituteId", Long.class);
    }

    public boolean validateRefreshToken(String token) {
            try {
                Jwts.parserBuilder()
                        .setSigningKey(refreshKey)
                        .build()
                        .parseClaimsJws(token);
                return true;
            } catch (JwtException e) {
                return false;
            }
        }

    public RefreshToken validateRefreshTokenWithDevice(
            String rawRefreshToken,
            String requestDeviceId,
            String requestUserAgent
    ) {

        // 1️⃣ Hash incoming token
        String tokenHash = hashToken(rawRefreshToken);

        // 2️⃣ Load token from DB
        RefreshToken refreshToken = refreshTokenRepository
                .findByTokenHash(tokenHash)
                .orElseThrow(() -> new RuntimeException("Refresh token not found"));

        // 3️⃣ Check revoked
        if (refreshToken.isRevoked()) {
            throw new RuntimeException("Refresh token revoked");
        }

        // 4️⃣ Check expiry
        if (refreshToken.getExpiresAt().isBefore(Instant.now())) {
            throw new RuntimeException("Refresh token expired");
        }

        // 5️⃣ Check rotation
        if (refreshToken.getReplacedBy() != null) {
            throw new RuntimeException("Refresh token already rotated");
        }

        // 6️⃣ Validate device
        if (!Objects.equals(refreshToken.getDeviceId(), requestDeviceId)) {
            refreshToken.setRevoked(true); // defensive revoke
            refreshTokenRepository.save(refreshToken);
            throw new RuntimeException("Device mismatch for refresh token so current token revoked");
        }

        // 7️⃣ (Optional) Validate user-agent
        if (refreshToken.getUserAgentHash() != null) {
            String incomingUaHash = DigestUtils.sha256Hex(requestUserAgent);
            if (!Objects.equals(refreshToken.getUserAgentHash(), incomingUaHash)) {
                refreshToken.setRevoked(true);
                refreshTokenRepository.save(refreshToken);
                throw new RuntimeException("User-Agent mismatch");
            }
        }

        // 8️⃣ Update usage metadata
        refreshToken.setLastUsedAt(Instant.now());
        refreshTokenRepository.save(refreshToken);
        return refreshToken;
    }


    public String hashToken(String token) {
        return DigestUtils.sha256Hex(token);
    }

}
