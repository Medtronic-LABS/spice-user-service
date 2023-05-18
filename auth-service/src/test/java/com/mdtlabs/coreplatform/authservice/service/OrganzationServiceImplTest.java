package com.mdtlabs.coreplatform.authservice.service;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.mdtlabs.coreplatform.authservice.repository.OrganizationRepository;
import com.mdtlabs.coreplatform.authservice.service.impl.OrganzationServiceImpl;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.entity.Organization;
import com.mdtlabs.coreplatform.util.TestConstants;
import com.mdtlabs.coreplatform.util.TestDataProvider;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OrganzationServiceImplTest {

    @InjectMocks
    OrganzationServiceImpl organizationService;

    @Mock
    private OrganizationRepository organizationRepository;

    @ParameterizedTest
    @ValueSource(strings = {Constants.COUNTRY, Constants.OPERATING_UNIT, Constants.ACCOUNT, Constants.SITE})
    void getChildOrganizations(String formName) {
        //given
        List<Organization> organizations = TestDataProvider.getOrganizations();
        organizations.get(0).setFormName(formName);
        Set<Long> childOrgIds = Set.of(TestConstants.ONE);

        //when
        when(organizationRepository.findByParentOrganizationId(1l)).thenReturn(organizations);
        when(organizationRepository.findByParentOrganizationIdIn(childOrgIds)).thenReturn(organizations);

        //then
        Set<Long> actualChildOrganizationIds = organizationService.getChildOrganizations(1l, formName);
        assertNotNull(childOrgIds);
        assertEquals(childOrgIds.size(), actualChildOrganizationIds.size());
        assertEquals(childOrgIds, actualChildOrganizationIds);
    }
}