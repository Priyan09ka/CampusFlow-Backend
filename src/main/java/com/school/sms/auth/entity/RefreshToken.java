package com.school.sms.auth.entity;

import lombok.Data;
import java.time.Instant;
import jakarta.persistence.*;
import com.school.sms.user.entity.User;

@Entity
@Table(name = "refresh_tokens")
@Data
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 🔗 User Foreign Key
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Unique ID inside refresh JWT
    @Column(nullable = false, unique = true, length = 100)
    private String jti;

    // Hashed refresh token (never store raw token)
    @Column(name = "token_hash", nullable = false, unique = true)
    private String tokenHash;

    // Server-generated session/device identifier
    @Column(name = "device_id", nullable = false, length = 100)
    private String deviceId;

    // Optional extra security signal
    @Column(name = "user_agent_hash")
    private String userAgentHash;

    // Token expiration
    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    // Revocation state
    @Column(nullable = false)
    private boolean revoked = false;

    // Rotation support (self reference)
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "replaced_by_token_id")
    private RefreshToken replacedBy;

    // Auditing
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "last_used_at")
    private Instant lastUsedAt;
}
