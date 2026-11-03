package com.mdtlabs.coreplatform.userservice.util;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;

class PersistentSessionRevokerTest {

    private EntityManager entityManager;
    private Query query;
    private PersistentSessionRevoker revoker;

    @BeforeEach
    void setUp() {
        entityManager = mock(EntityManager.class);
        query = mock(Query.class);
        when(entityManager.createNativeQuery(anyString())).thenReturn(query);
        when(query.setParameter(anyString(), org.mockito.ArgumentMatchers.any())).thenReturn(query);
        revoker = new PersistentSessionRevoker();
        ReflectionTestUtils.setField(revoker, "entityManager", entityManager);
    }

    @Test
    void revokesOnlyLiveSessionsOfTheGivenUsers() {
        revoker.revokeForUsers(Set.of(7L));

        ArgumentCaptor<String> sql = ArgumentCaptor.forClass(String.class);
        verify(entityManager).createNativeQuery(sql.capture());
        org.junit.jupiter.api.Assertions.assertTrue(sql.getValue().contains("UPDATE persistent_session"));
        org.junit.jupiter.api.Assertions.assertTrue(sql.getValue().contains("user_id IN (:userIds)"));
        org.junit.jupiter.api.Assertions.assertTrue(sql.getValue().contains("revoked_at IS NULL"));
        verify(query).setParameter("userIds", List.of(7L));
        verify(query).executeUpdate();
    }

    @Test
    void nullOrEmptyIsANoOp() {
        revoker.revokeForUsers(null);
        revoker.revokeForUsers(List.of());

        verify(entityManager, never()).createNativeQuery(anyString());
    }

    @Test
    void databaseFailureIsSwallowedSoPasswordChangeStillSucceeds() {
        when(query.executeUpdate()).thenThrow(new RuntimeException("table missing"));

        assertDoesNotThrow(() -> revoker.revokeForUsers(List.of(1L)));
    }

    @Test
    void runsInItsOwnTransactionSoASwallowedFailureCannotAbortTheCallers() throws NoSuchMethodException {
        org.springframework.transaction.annotation.Transactional tx = PersistentSessionRevoker.class
                .getMethod("revokeForUsers", java.util.Collection.class)
                .getAnnotation(org.springframework.transaction.annotation.Transactional.class);

        org.junit.jupiter.api.Assertions.assertEquals(
                org.springframework.transaction.annotation.Propagation.REQUIRES_NEW, tx.propagation());
    }
}
