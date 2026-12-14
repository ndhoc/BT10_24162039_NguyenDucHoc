package com.nguyenduchoc.bt10.service;

import com.nguyenduchoc.bt10.entity.AuthSession;
import com.nguyenduchoc.bt10.repository.AuthSessionRepository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
public class TokenManager {
    public record TokenPair(String token, String refreshToken, long expiresInSeconds) {}

    private final AuthSessionRepository sessions;
    private final CustomUserDetailsService users;
    private final JwtService jwt;
    private final SecureRandom random = new SecureRandom();
    private final long refreshLifetimeMillis;

    public TokenManager(AuthSessionRepository sessions, CustomUserDetailsService users, JwtService jwt,
            @Value("${security.jwt.refresh-expiration-time:604800000}") long refreshLifetimeMillis) {
        if (refreshLifetimeMillis <= 0) throw new IllegalArgumentException("Refresh lifetime must be positive");
        this.sessions = sessions;
        this.users = users;
        this.jwt = jwt;
        this.refreshLifetimeMillis = refreshLifetimeMillis;
    }

    @Transactional
    public TokenPair login(String email) {
        JwtService.SignedAccess access = jwt.issueAccess(email);
        String refresh = newRefreshToken();
        sessions.save(new AuthSession(email, access.jti(), hash(refresh),
                Instant.now().plusMillis(refreshLifetimeMillis)));
        return new TokenPair(access.token(), refresh, jwt.lifetimeSeconds());
    }

    @Transactional
    public TokenPair refresh(String refreshToken) {
        AuthSession session = sessions.lockByRefreshHash(hash(refreshToken))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid refresh token"));
        if (session.isRevoked() || !session.getRefreshExpiresAt().isAfter(Instant.now())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Revoked or expired refresh token");
        }
        UserDetails user = users.loadUserByUsername(session.getEmail());
        if (!user.isEnabled() || !user.isAccountNonLocked()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Account disabled");
        }
        JwtService.SignedAccess access = jwt.issueAccess(user.getUsername());
        String nextRefresh = newRefreshToken();
        session.rotate(access.jti(), hash(nextRefresh), Instant.now().plusMillis(refreshLifetimeMillis));
        return new TokenPair(access.token(), nextRefresh, jwt.lifetimeSeconds());
    }

    @Transactional
    public void revoke(String refreshToken) {
        sessions.lockByRefreshHash(hash(refreshToken)).ifPresent(AuthSession::revoke);
    }

    @Transactional(readOnly = true)
    public boolean isAccessActive(String jti, String email) {
        return sessions.findByAccessJtiAndEmailIgnoreCase(jti, email)
                .filter(session -> !session.isRevoked() && session.getRefreshExpiresAt().isAfter(Instant.now()))
                .isPresent();
    }

    private String newRefreshToken() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception ex) {
            throw new IllegalStateException("Cannot hash refresh token", ex);
        }
    }
}
