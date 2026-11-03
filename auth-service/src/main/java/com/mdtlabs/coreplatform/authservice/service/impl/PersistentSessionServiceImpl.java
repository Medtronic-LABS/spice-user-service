package com.mdtlabs.coreplatform.authservice.service.impl;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Collection;
import java.util.Date;
import java.util.HexFormat;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.authservice.exception.InvalidPersistentSessionException;
import com.mdtlabs.coreplatform.authservice.model.PersistentSession;
import com.mdtlabs.coreplatform.authservice.repository.PersistentSessionRepository;
import com.mdtlabs.coreplatform.authservice.service.PersistentSessionService;

/**
 * {@inheritDoc}
 */
@Service
public class PersistentSessionServiceImpl implements PersistentSessionService {

    private static final int TOKEN_BYTES = 32;
    private static final int MAX_USER_AGENT_LENGTH = 512;
    private static final int MAX_IP_LENGTH = 64;
    private static final long PURGE_RETENTION_DAYS = 7;

    private final SecureRandom secureRandom = new SecureRandom();

    private final PersistentSessionRepository repository;

    @Value("${app.persistent-session.enabled:true}")
    private boolean enabled;

    @Value("${app.persistent-session.days:14}")
    private long lifetimeDays;

    @Value("${app.persistent-session.grace-seconds:15}")
    private long graceSeconds;

    @Autowired
    public PersistentSessionServiceImpl(PersistentSessionRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    @Override
    public long getLifetimeSeconds() {
        return TimeUnit.DAYS.toSeconds(lifetimeDays);
    }

    @Override
    public IssuedSession issue(Long userId, String client, String userAgent, String ipAddress) {
        Date now = new Date();
        Date expiresAt = new Date(now.getTime() + TimeUnit.DAYS.toMillis(lifetimeDays));
        return create(userId, client, userAgent, ipAddress, UUID.randomUUID().toString(), now, expiresAt).issued();
    }

    @Override
    public RotatedSession rotate(String rawToken, String userAgent, String ipAddress) {
        if (StringUtils.isBlank(rawToken)) {
            throw new InvalidPersistentSessionException("missing token");
        }
        Date now = new Date();
        PersistentSession current = repository.findByTokenHash(hash(rawToken))
                .orElseThrow(() -> new InvalidPersistentSessionException("unknown token"));
        if (null != current.getRevokedAt()) {
            return handleRevoked(current, now);
        }
        if (!current.getExpiresAt().after(now)) {
            throw new InvalidPersistentSessionException("expired token");
        }
        if (repository.revokeIfActive(current.getId(), now) == 0) {
            // Lost a rotation race with another request carrying the same cookie.
            throw new InvalidPersistentSessionException("concurrent rotation", true);
        }
        Created created = create(current.getUserId(), current.getClient(), userAgent, ipAddress,
                current.getFamilyId(), now, current.getExpiresAt());
        repository.markReplaced(current.getId(), created.id());
        return new RotatedSession(current.getUserId(), current.getClient(), created.issued().token(),
                current.getExpiresAt(), current.getId(), created.id());
    }

    @Override
    public void rollbackRotation(RotatedSession rotated) {
        if (null == rotated || null == rotated.previousId() || null == rotated.newId()) {
            return;
        }
        repository.deleteById(rotated.newId());
        repository.reactivate(rotated.previousId());
    }

    @Override
    public void revokeByToken(String rawToken) {
        if (StringUtils.isBlank(rawToken)) {
            return;
        }
        repository.findByTokenHash(hash(rawToken))
                .ifPresent(session -> repository.revokeFamily(session.getFamilyId(), new Date()));
    }

    @Override
    public void revokeAllForUsers(Collection<Long> userIds) {
        if (null == userIds || userIds.isEmpty()) {
            return;
        }
        repository.revokeAllForUsers(userIds, new Date());
    }

    @Override
    @Scheduled(cron = "${app.persistent-session.purge-cron:0 30 3 * * *}")
    public int purgeExpired() {
        return repository.deleteExpiredBefore(
                new Date(System.currentTimeMillis() - TimeUnit.DAYS.toMillis(PURGE_RETENTION_DAYS)));
    }

    /**
     * A revoked token that was rotated within the grace window is a concurrent tab, not an attack.
     * A rotated token replayed later means the old cookie was copied: kill the whole family.
     */
    private RotatedSession handleRevoked(PersistentSession session, Date now) {
        boolean rotated = null != session.getReplacedBy();
        if (rotated && now.getTime() - session.getRevokedAt().getTime() <= TimeUnit.SECONDS.toMillis(graceSeconds)) {
            throw new InvalidPersistentSessionException("concurrent rotation", true);
        }
        if (rotated) {
            repository.revokeFamily(session.getFamilyId(), now);
        }
        throw new InvalidPersistentSessionException(rotated ? "reused token" : "revoked token");
    }

    private Created create(Long userId, String client, String userAgent, String ipAddress, String familyId,
                           Date now, Date expiresAt) {
        String token = newToken();
        PersistentSession session = new PersistentSession();
        session.setUserId(userId);
        session.setTokenHash(hash(token));
        session.setFamilyId(familyId);
        session.setClient(client);
        session.setUserAgent(StringUtils.abbreviate(userAgent, MAX_USER_AGENT_LENGTH));
        session.setIpAddress(StringUtils.abbreviate(ipAddress, MAX_IP_LENGTH));
        session.setLastUsedAt(now);
        session.setExpiresAt(expiresAt);
        PersistentSession saved = repository.save(session);
        return new Created(saved.getId(), new IssuedSession(token, expiresAt));
    }

    private String newToken() {
        byte[] bytes = new byte[TOKEN_BYTES];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /** SHA-256 is sufficient (not bcrypt) because the token is 256 bits of CSPRNG output, not a password. */
    public static String hash(String token) {
        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private record Created(Long id, IssuedSession issued) {
    }
}
