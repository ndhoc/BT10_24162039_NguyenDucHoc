package com.nguyenduchoc.bt10.service;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
    public record SignedAccess(String token, String jti) {}
    public record VerifiedAccess(String email, String jti) {}
    private final byte[] secret;
    private final long lifetimeSeconds;

    public JwtService(@Value("${security.jwt.secret-key}") String key,
            @Value("${security.jwt.expiration-time:3600000}") long lifetimeMillis) {
        secret = key.getBytes(StandardCharsets.UTF_8);
        if (secret.length < 32) throw new IllegalArgumentException("JWT secret must be at least 32 bytes");
        if (lifetimeMillis < 1000) throw new IllegalArgumentException("JWT lifetime must be at least one second");
        lifetimeSeconds = lifetimeMillis / 1000;
    }

    public String issue(String email) {
        return issueAccess(email).token();
    }

    public SignedAccess issueAccess(String email) {
        try {
            Instant now = Instant.now();
            String jti = UUID.randomUUID().toString();
            JWTClaimsSet claims = new JWTClaimsSet.Builder()
                    .issuer("bt10")
                    .subject(email)
                    .issueTime(Date.from(now))
                    .expirationTime(Date.from(now.plusSeconds(lifetimeSeconds)))
                    .jwtID(jti)
                    .build();
            SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
            jwt.sign(new MACSigner(secret));
            return new SignedAccess(jwt.serialize(), jti);
        } catch (Exception ex) {
            throw new IllegalStateException("Cannot create JWT", ex);
        }
    }

    public long lifetimeSeconds() {
        return lifetimeSeconds;
    }

    public String verify(String token) {
        return verifyAccess(token).email();
    }

    public VerifiedAccess verifyAccess(String token) {
        try {
            SignedJWT jwt = SignedJWT.parse(token);
            JWTClaimsSet claims = jwt.getJWTClaimsSet();
            if (!JWSAlgorithm.HS256.equals(jwt.getHeader().getAlgorithm())
                    || !jwt.verify(new MACVerifier(secret))
                    || !"bt10".equals(claims.getIssuer())
                    || claims.getSubject() == null || claims.getSubject().isBlank()
                    || claims.getJWTID() == null || claims.getJWTID().isBlank()
                    || claims.getExpirationTime() == null
                    || !claims.getExpirationTime().after(new Date())) {
                throw new IllegalArgumentException("Invalid or expired JWT");
            }
            return new VerifiedAccess(claims.getSubject(), claims.getJWTID());
        } catch (ParseException ex) {
            throw new IllegalArgumentException("Invalid JWT", ex);
        } catch (Exception ex) {
            throw new IllegalArgumentException("Invalid or expired JWT", ex);
        }
    }
}

