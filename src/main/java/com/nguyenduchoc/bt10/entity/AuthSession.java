package com.nguyenduchoc.bt10.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;

@Entity
@Table(name = "auth_sessions")
public class AuthSession {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Version
    private long version;
    @Column(nullable = false, length = 254)
    private String email;
    @Column(nullable = false, unique = true, length = 64)
    private String accessJti;
    @Column(nullable = false, unique = true, length = 64)
    private String refreshHash;
    @Column(nullable = false)
    private Instant refreshExpiresAt;
    @Column(nullable = false)
    private boolean revoked;

    protected AuthSession() {}

    public AuthSession(String email, String accessJti, String refreshHash, Instant refreshExpiresAt) {
        this.email = email;
        this.accessJti = accessJti;
        this.refreshHash = refreshHash;
        this.refreshExpiresAt = refreshExpiresAt;
    }

    public String getEmail() { return email; }
    public String getAccessJti() { return accessJti; }
    public Instant getRefreshExpiresAt() { return refreshExpiresAt; }
    public boolean isRevoked() { return revoked; }
    public void rotate(String newJti, String newHash, Instant newExpiry) {
        accessJti = newJti;
        refreshHash = newHash;
        refreshExpiresAt = newExpiry;
    }
    public void revoke() { revoked = true; }
}
