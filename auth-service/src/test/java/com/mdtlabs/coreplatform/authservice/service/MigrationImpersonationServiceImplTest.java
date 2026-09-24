package com.mdtlabs.coreplatform.authservice.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.mdtlabs.coreplatform.authservice.authenticationserver.DistrictCodeResolver;
import com.mdtlabs.coreplatform.authservice.common.TestDataProvider;
import com.mdtlabs.coreplatform.authservice.repository.UserRepository;
import com.mdtlabs.coreplatform.authservice.service.impl.MigrationImpersonationServiceImpl;
import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.commonservice.common.exception.ForbiddenException;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.ContextsDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;
import com.mdtlabs.coreplatform.commonservice.common.repository.AuditLogRepository;
import com.mdtlabs.coreplatform.commonservice.common.security.InternalAssertionService;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class MigrationImpersonationServiceImplTest {

    @InjectMocks
    MigrationImpersonationServiceImpl migrationImpersonationService;

    @Mock
    UserRepository userRepository;

    @Mock
    InternalAssertionService internalAssertionService;

    @Mock
    AuditLogRepository auditLogRepository;

    @Mock
    DistrictCodeResolver districtCodeResolver;

    private UserContextDTO authorizedCaller() {
        UserContextDTO caller = new UserContextDTO();
        caller.setId(9L);
        caller.setUsername("job-user@spice.com");
        caller.setIsJobUser(true);
        Role migrationRole = new Role();
        migrationRole.setName(Constants.ROLE_MIGRATION_IMPERSONATOR);
        caller.setRoles(List.of(migrationRole));
        return caller;
    }

    @Test
    void mintAssertionForUserThrowsForbiddenWhenCallerIsNotJobUser() {
        UserContextDTO caller = authorizedCaller();
        caller.setIsJobUser(false);

        assertThrows(ForbiddenException.class,
                () -> migrationImpersonationService.mintAssertionForUser(caller, 1L));
        verify(userRepository, never()).findById(any());
    }

    @Test
    void mintAssertionForUserThrowsForbiddenWhenCallerLacksImpersonatorRole() {
        UserContextDTO caller = new UserContextDTO();
        caller.setIsJobUser(true);
        caller.setRoles(List.of());

        assertThrows(ForbiddenException.class,
                () -> migrationImpersonationService.mintAssertionForUser(caller, 1L));
        verify(userRepository, never()).findById(any());
    }

    @Test
    void mintAssertionForUserThrowsDataNotFoundWhenTargetUserMissing() {
        when(userRepository.findById(42L)).thenReturn(Optional.empty());

        assertThrows(DataNotFoundException.class,
                () -> migrationImpersonationService.mintAssertionForUser(authorizedCaller(), 42L));
    }

    @Test
    void mintAssertionForUserThrowsDataNotFoundWhenTargetUserIsDeleted() {
        User deletedUser = TestDataProvider.getUser();
        deletedUser.setDeleted(true);
        when(userRepository.findById(deletedUser.getId())).thenReturn(Optional.of(deletedUser));

        assertThrows(DataNotFoundException.class,
                () -> migrationImpersonationService.mintAssertionForUser(authorizedCaller(), deletedUser.getId()));
    }

    @Test
    void mintAssertionForUserMintsAssertionForInactiveTargetAndAudits() {
        User targetUser = TestDataProvider.getUser();
        targetUser.setActive(false);
        when(userRepository.findById(targetUser.getId())).thenReturn(Optional.of(targetUser));
        when(districtCodeResolver.resolve(targetUser)).thenReturn(null);
        when(internalAssertionService.mint(any())).thenReturn("minted-assertion");

        UserContextDTO caller = authorizedCaller();
        ContextsDTO response = migrationImpersonationService.mintAssertionForUser(caller, targetUser.getId());

        assertNotNull(response);
        assertEquals("minted-assertion", response.getInternalAssertion());
        assertEquals(targetUser.getUsername(), response.getUserDetail().getUsername());
        assertEquals(Boolean.FALSE, response.getUserDetail().getIsJobUser());
        verify(auditLogRepository).save(any());
    }
}
