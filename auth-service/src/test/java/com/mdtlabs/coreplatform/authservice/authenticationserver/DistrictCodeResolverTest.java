package com.mdtlabs.coreplatform.authservice.authenticationserver;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.mdtlabs.coreplatform.authservice.common.TestDataProvider;
import com.mdtlabs.coreplatform.authservice.repository.DistrictRepository;
import com.mdtlabs.coreplatform.authservice.repository.HealthFacilityRepository;
import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Organization;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Village;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class DistrictCodeResolverTest {

    @InjectMocks
    DistrictCodeResolver districtCodeResolver;

    @Mock
    private DistrictRepository districtRepository;

    @Mock
    private HealthFacilityRepository healthFacilityRepository;

    private Village village(long id, long districtId) {
        Village village = new Village();
        village.setId(id);
        village.setDistrictId(districtId);
        return village;
    }

    private Organization organization(long id) {
        // Organization's Lombok equals/hashCode ignores the inherited BaseEntity id, so
        // formDataId (a declared field) is set too to keep distinct instances distinct in a Set.
        Organization organization = new Organization();
        organization.setId(id);
        organization.setFormDataId(id);
        return organization;
    }

    @Test
    void resolve_singleDistrict_returnsCode() {
        //given
        User user = TestDataProvider.getUser();
        user.setVillages(List.of(village(1L, 10L), village(2L, 10L)));
        when(districtRepository.findDistinctCodesByVillageIds(Set.of(1L, 2L))).thenReturn(Set.of("52"));

        //when
        String districtCode = districtCodeResolver.resolve(user);

        //then
        Assertions.assertEquals("52", districtCode);
    }

    @Test
    void resolve_multipleDistricts_returnsNull() {
        //given
        User user = TestDataProvider.getUser();
        user.setVillages(List.of(village(1L, 10L), village(2L, 20L)));
        when(districtRepository.findDistinctCodesByVillageIds(Set.of(1L, 2L))).thenReturn(Set.of("52", "53"));

        //when
        String districtCode = districtCodeResolver.resolve(user);

        //then
        Assertions.assertNull(districtCode);
    }

    @Test
    void resolve_noVillagesNoOrganizations_returnsNullWithoutQuerying() {
        //given
        User user = TestDataProvider.getUser();
        user.setVillages(new ArrayList<>());
        user.setOrganizations(Set.of());

        //when
        String districtCode = districtCodeResolver.resolve(user);

        //then
        Assertions.assertNull(districtCode);
        verify(districtRepository, never()).findDistinctCodesByVillageIds(any());
        verify(healthFacilityRepository, never()).findDistinctDistrictCodesByOrganizationIds(any());
    }

    @Test
    void resolve_noVillagesSingleFacilityDistrict_returnsCode() {
        //given
        User user = TestDataProvider.getUser();
        user.setVillages(new ArrayList<>());
        user.setOrganizations(Set.of(organization(182L)));
        when(healthFacilityRepository.findDistinctDistrictCodesByOrganizationIds(Set.of(182L))).thenReturn(Set.of("52"));

        //when
        String districtCode = districtCodeResolver.resolve(user);

        //then
        Assertions.assertEquals("52", districtCode);
        verify(districtRepository, never()).findDistinctCodesByVillageIds(any());
    }

    @Test
    void resolve_noVillagesMultipleFacilityDistricts_returnsNull() {
        //given
        User user = TestDataProvider.getUser();
        user.setVillages(new ArrayList<>());
        user.setOrganizations(Set.of(organization(182L), organization(183L)));
        when(healthFacilityRepository.findDistinctDistrictCodesByOrganizationIds(Set.of(182L, 183L))).thenReturn(Set.of("52", "27"));

        //when
        String districtCode = districtCodeResolver.resolve(user);

        //then
        Assertions.assertNull(districtCode);
    }

    @Test
    void resolve_telecounselor_returnsNullWithoutQuerying() {
        //given
        User user = TestDataProvider.getUser();
        Role telecounselorRole = TestDataProvider.getRole();
        telecounselorRole.setName(Constants.ROLE_TECHNICAL_TELECOUNSELOR);
        telecounselorRole.setTelecounselor(true);
        user.setRoles(Set.of(telecounselorRole));
        user.setVillages(List.of(village(1L, 10L)));

        //when
        String districtCode = districtCodeResolver.resolve(user);

        //then
        Assertions.assertNull(districtCode);
        verify(districtRepository, never()).findDistinctCodesByVillageIds(any());
        verify(healthFacilityRepository, never()).findDistinctDistrictCodesByOrganizationIds(any());
    }

    private User heUser() {
        User user = TestDataProvider.getUser();
        Role heRole = TestDataProvider.getRole();
        heRole.setName(Constants.ROLE_HE);
        heRole.setChiefdomScoped(true);
        user.setRoles(Set.of(heRole));
        user.setVillages(new ArrayList<>());
        user.setOrganizations(Set.of());
        return user;
    }

    @Test
    void resolve_chiefdomScopedSingleDistrict_returnsCode() {
        //given
        User user = heUser();
        when(districtRepository.findDistinctCodesByUserChiefdoms(user.getId())).thenReturn(Set.of("52"));

        //when
        String districtCode = districtCodeResolver.resolve(user);

        //then
        Assertions.assertEquals("52", districtCode);
    }

    @Test
    void resolve_chiefdomScopedMultipleDistricts_returnsNull() {
        //given
        User user = heUser();
        when(districtRepository.findDistinctCodesByUserChiefdoms(user.getId())).thenReturn(Set.of("52", "27"));

        //when
        String districtCode = districtCodeResolver.resolve(user);

        //then
        Assertions.assertNull(districtCode);
    }

    @Test
    void resolve_nonChiefdomScopedWithoutVillagesOrOrganizations_doesNotQueryChiefdoms() {
        //given
        User user = TestDataProvider.getUser();
        user.setVillages(new ArrayList<>());
        user.setOrganizations(Set.of());

        //when
        districtCodeResolver.resolve(user);

        //then
        verify(districtRepository, never()).findDistinctCodesByUserChiefdoms(any());
    }
}
