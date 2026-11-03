package com.mdtlabs.coreplatform.authservice.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import com.mdtlabs.coreplatform.authservice.exception.InvalidPersistentSessionException;
import com.mdtlabs.coreplatform.authservice.model.PersistentSession;
import com.mdtlabs.coreplatform.authservice.repository.PersistentSessionRepository;
import com.mdtlabs.coreplatform.authservice.service.impl.PersistentSessionServiceImpl;

/**
 * Drives {@link PersistentSessionServiceImpl} against a tiny in-memory stand-in for the repository so
 * rotation, reuse detection and revocation are tested as behaviour, not as mock interactions.
 */
class PersistentSessionServiceTest {

    private final List<PersistentSession> rows = new ArrayList<>();
    private PersistentSessionRepository repository;
    private PersistentSessionServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(PersistentSessionRepository.class);
        when(repository.save(any(PersistentSession.class))).thenAnswer(invocation -> {
            PersistentSession session = invocation.getArgument(0);
            if (null == session.getId()) {
                session.setId((long) rows.size() + 1);
                rows.add(session);
            }
            return session;
        });
        when(repository.findByTokenHash(any())).thenAnswer(invocation -> rows.stream()
                .filter(row -> row.getTokenHash().equals(invocation.getArgument(0))).findFirst());
        when(repository.revokeIfActive(anyLong(), any(Date.class))).thenAnswer(invocation -> {
            PersistentSession row = byId(invocation.getArgument(0));
            if (null != row.getRevokedAt()) {
                return 0;
            }
            row.setRevokedAt(invocation.getArgument(1));
            return 1;
        });
        when(repository.markReplaced(anyLong(), anyLong())).thenAnswer(invocation -> {
            byId(invocation.getArgument(0)).setReplacedBy(invocation.getArgument(1));
            return 1;
        });
        when(repository.revokeFamily(any(), any(Date.class))).thenAnswer(invocation -> {
            int count = 0;
            for (PersistentSession row : rows) {
                if (row.getFamilyId().equals(invocation.getArgument(0)) && null == row.getRevokedAt()) {
                    row.setRevokedAt(invocation.getArgument(1));
                    count++;
                }
            }
            return count;
        });
        when(repository.revokeAllForUsers(any(), any(Date.class))).thenAnswer(invocation -> {
            Collection<Long> userIds = invocation.getArgument(0);
            int count = 0;
            for (PersistentSession row : rows) {
                if (userIds.contains(row.getUserId()) && null == row.getRevokedAt()) {
                    row.setRevokedAt(invocation.getArgument(1));
                    count++;
                }
            }
            return count;
        });
        when(repository.reactivate(anyLong())).thenAnswer(invocation -> {
            PersistentSession row = byId(invocation.getArgument(0));
            row.setRevokedAt(null);
            row.setReplacedBy(null);
            return 1;
        });
        org.mockito.Mockito.doAnswer(invocation -> {
            rows.removeIf(row -> row.getId().equals(invocation.getArgument(0)));
            return null;
        }).when(repository).deleteById(anyLong());
        service = new PersistentSessionServiceImpl(repository);
        ReflectionTestUtils.setField(service, "enabled", true);
        ReflectionTestUtils.setField(service, "lifetimeDays", 14L);
        ReflectionTestUtils.setField(service, "graceSeconds", 15L);
    }

    private PersistentSession byId(Long id) {
        return rows.stream().filter(row -> row.getId().equals(id)).findFirst().orElseThrow();
    }

    @Test
    void issue_storesOnlyHashOfOpaqueToken() {
        PersistentSessionService.IssuedSession issued = service.issue(1L, "web", "UA", "10.0.0.1");

        assertEquals(1, rows.size());
        PersistentSession row = rows.get(0);
        assertNotEquals(issued.token(), row.getTokenHash());
        assertEquals(64, row.getTokenHash().length());
        assertEquals(PersistentSessionServiceImpl.hash(issued.token()), row.getTokenHash());
        assertTrue(issued.token().length() >= 43, "256 bits base64url");
        assertFalse(issued.token().contains("="));
        assertEquals(1L, row.getUserId());
        assertNotNull(row.getFamilyId());
    }

    @Test
    void issue_setsAbsoluteExpiryFromConfiguredDays() {
        PersistentSessionService.IssuedSession issued = service.issue(1L, "web", null, null);

        long delta = issued.expiresAt().getTime() - System.currentTimeMillis();
        assertTrue(Math.abs(delta - TimeUnit.DAYS.toMillis(14)) < 5_000);
        assertEquals(TimeUnit.DAYS.toSeconds(14), service.getLifetimeSeconds());
    }

    @Test
    void issue_producesDistinctTokensAndFamilies() {
        PersistentSessionService.IssuedSession first = service.issue(1L, "web", null, null);
        PersistentSessionService.IssuedSession second = service.issue(1L, "web", null, null);

        assertNotEquals(first.token(), second.token());
        assertNotEquals(rows.get(0).getFamilyId(), rows.get(1).getFamilyId());
    }

    @Test
    void issue_truncatesOversizedUserAgent() {
        service.issue(1L, "web", "x".repeat(5_000), "1".repeat(500));

        assertEquals(512, rows.get(0).getUserAgent().length());
        assertEquals(64, rows.get(0).getIpAddress().length());
    }

    @Test
    void rotate_replacesTokenKeepsFamilyAndDoesNotExtendExpiry() {
        PersistentSessionService.IssuedSession issued = service.issue(1L, "web", "UA", "ip");

        PersistentSessionService.RotatedSession rotated = service.rotate(issued.token(), "UA2", "ip2");

        assertEquals(1L, rotated.userId());
        assertEquals("web", rotated.client());
        assertNotEquals(issued.token(), rotated.token());
        assertEquals(issued.expiresAt(), rotated.expiresAt());
        assertEquals(2, rows.size());
        assertNotNull(rows.get(0).getRevokedAt());
        assertEquals(2L, rows.get(0).getReplacedBy());
        assertEquals(rows.get(0).getFamilyId(), rows.get(1).getFamilyId());
        assertEquals(issued.expiresAt(), rows.get(1).getExpiresAt());
        assertEquals("UA2", rows.get(1).getUserAgent());
    }

    @Test
    void rotate_chainWorksRepeatedly() {
        PersistentSessionService.IssuedSession issued = service.issue(1L, "web", null, null);
        String token = issued.token();
        for (int i = 0; i < 3; i++) {
            token = service.rotate(token, null, null).token();
        }
        assertEquals(4, rows.size());
        assertNull(rows.get(3).getRevokedAt());
    }

    private static void assertNull(Object value) {
        org.junit.jupiter.api.Assertions.assertNull(value);
    }

    @Test
    void rotate_rejectsUnknownBlankAndGarbageTokens() {
        assertThrows(InvalidPersistentSessionException.class, () -> service.rotate("nope", null, null));
        assertThrows(InvalidPersistentSessionException.class, () -> service.rotate("", null, null));
        assertThrows(InvalidPersistentSessionException.class, () -> service.rotate(null, null, null));
        assertThrows(InvalidPersistentSessionException.class, () -> service.rotate("a'; DROP TABLE x;--", null, null));
        assertTrue(rows.isEmpty());
    }

    @Test
    void rotate_rejectsExpiredToken() {
        PersistentSessionService.IssuedSession issued = service.issue(1L, "web", null, null);
        rows.get(0).setExpiresAt(new Date(System.currentTimeMillis() - 1_000));

        assertThrows(InvalidPersistentSessionException.class, () -> service.rotate(issued.token(), null, null));
        verify(repository, never()).revokeIfActive(anyLong(), any());
        assertEquals(1, rows.size(), "no replacement issued for an expired token");
    }

    @Test
    void rotate_reuseAfterGraceRevokesWholeFamily() {
        PersistentSessionService.IssuedSession issued = service.issue(1L, "web", null, null);
        PersistentSessionService.RotatedSession rotated = service.rotate(issued.token(), null, null);
        rows.get(0).setRevokedAt(new Date(System.currentTimeMillis() - 60_000));

        InvalidPersistentSessionException thrown = assertThrows(InvalidPersistentSessionException.class,
                () -> service.rotate(issued.token(), null, null));

        assertFalse(thrown.isConcurrentRotation());
        assertNotNull(rows.get(1).getRevokedAt(), "the stolen-cookie replay kills the legitimate successor too");
        assertThrows(InvalidPersistentSessionException.class, () -> service.rotate(rotated.token(), null, null));
    }

    @Test
    void rotate_reuseWithinGraceIsConcurrentNotAttack() {
        PersistentSessionService.IssuedSession issued = service.issue(1L, "web", null, null);
        PersistentSessionService.RotatedSession rotated = service.rotate(issued.token(), null, null);

        InvalidPersistentSessionException thrown = assertThrows(InvalidPersistentSessionException.class,
                () -> service.rotate(issued.token(), null, null));

        assertTrue(thrown.isConcurrentRotation());
        assertNull(rows.get(1).getRevokedAt());
        assertEquals(2, rows.size(), "no extra session minted");
        service.rotate(rotated.token(), null, null);
    }

    @Test
    void rotate_losingARaceIsReportedAsConcurrent() {
        PersistentSessionService.IssuedSession issued = service.issue(1L, "web", null, null);
        when(repository.revokeIfActive(anyLong(), any(Date.class))).thenReturn(0);

        InvalidPersistentSessionException thrown = assertThrows(InvalidPersistentSessionException.class,
                () -> service.rotate(issued.token(), null, null));

        assertTrue(thrown.isConcurrentRotation());
        assertEquals(1, rows.size());
    }

    @Test
    void rotate_explicitlyRevokedTokenIsRejectedWithoutFamilyWipe() {
        PersistentSessionService.IssuedSession issued = service.issue(1L, "web", null, null);
        service.revokeAllForUsers(List.of(1L));

        InvalidPersistentSessionException thrown = assertThrows(InvalidPersistentSessionException.class,
                () -> service.rotate(issued.token(), null, null));

        assertFalse(thrown.isConcurrentRotation());
        verify(repository, never()).revokeFamily(any(), any());
    }

    @Test
    void revokeByToken_revokesWholeFamilyAndIgnoresUnknown() {
        PersistentSessionService.IssuedSession issued = service.issue(1L, "web", null, null);
        String latest = service.rotate(issued.token(), null, null).token();

        service.revokeByToken("unknown");
        service.revokeByToken(null);
        service.revokeByToken(latest);

        assertTrue(rows.stream().allMatch(row -> null != row.getRevokedAt()));
        assertThrows(InvalidPersistentSessionException.class, () -> service.rotate(latest, null, null));
    }

    @Test
    void revokeAllForUsers_onlyTouchesGivenUsers() {
        String mine = service.issue(1L, "web", null, null).token();
        String other = service.issue(2L, "web", null, null).token();

        service.revokeAllForUsers(List.of(1L));
        service.revokeAllForUsers(List.of());
        service.revokeAllForUsers(null);

        assertThrows(InvalidPersistentSessionException.class, () -> service.rotate(mine, null, null));
        assertEquals(2L, service.rotate(other, null, null).userId());
    }

    @Test
    void purgeExpired_deletesOnlyBeyondRetention() {
        when(repository.deleteExpiredBefore(any(Date.class))).thenReturn(3);

        assertEquals(3, service.purgeExpired());

        org.mockito.ArgumentCaptor<Date> cutoff = org.mockito.ArgumentCaptor.forClass(Date.class);
        verify(repository).deleteExpiredBefore(cutoff.capture());
        long ageDays = (System.currentTimeMillis() - cutoff.getValue().getTime()) / TimeUnit.DAYS.toMillis(1);
        assertEquals(7, ageDays);
    }

    @Test
    void isEnabled_reflectsConfiguration() {
        assertTrue(service.isEnabled());
        ReflectionTestUtils.setField(service, "enabled", false);
        assertFalse(service.isEnabled());
        verify(repository, never()).save(eq(null));
    }

    @Test
    void rollbackRotation_makesThePreviousTokenUsableAgainAndDropsTheSuccessor() {
        PersistentSessionService.IssuedSession issued = service.issue(1L, "web", null, null);
        PersistentSessionService.RotatedSession rotated = service.rotate(issued.token(), null, null);
        assertEquals(2, rows.size());

        service.rollbackRotation(rotated);

        assertEquals(1, rows.size(), "unissued successor removed");
        assertNull(rows.get(0).getRevokedAt());
        assertNull(rows.get(0).getReplacedBy());
        PersistentSessionService.RotatedSession retry = service.rotate(issued.token(), null, null);
        assertEquals(1L, retry.userId(), "the browser's old cookie still works after the failed attempt");
    }

    @Test
    void rollbackRotation_ignoresNullAndIdlessRotations() {
        service.rollbackRotation(null);
        service.rollbackRotation(new PersistentSessionService.RotatedSession(1L, "web", "t", new Date()));

        verify(repository, never()).deleteById(anyLong());
        verify(repository, never()).reactivate(anyLong());
    }

    @Test
    void rotate_reportsBothRowIds() {
        PersistentSessionService.IssuedSession issued = service.issue(1L, "web", null, null);

        PersistentSessionService.RotatedSession rotated = service.rotate(issued.token(), null, null);

        assertEquals(1L, rotated.previousId());
        assertEquals(2L, rotated.newId());
    }
}
