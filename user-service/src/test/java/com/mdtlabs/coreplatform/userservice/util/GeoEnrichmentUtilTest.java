package com.mdtlabs.coreplatform.userservice.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.mdtlabs.coreplatform.commonservice.common.model.dto.ChiefdomSummaryDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.DistrictSummaryDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserResponseDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.VillageDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Chiefdom;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.District;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Division;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.UserChiefdom;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.UserDivision;
import com.mdtlabs.coreplatform.userservice.repository.ChiefdomRepository;
import com.mdtlabs.coreplatform.userservice.repository.DistrictRepository;
import com.mdtlabs.coreplatform.userservice.repository.DivisionRepository;
import com.mdtlabs.coreplatform.userservice.repository.UserChiefdomRepository;
import com.mdtlabs.coreplatform.userservice.repository.UserDistrictRepository;
import com.mdtlabs.coreplatform.userservice.repository.UserDivisionRepository;

@ExtendWith(MockitoExtension.class)
class GeoEnrichmentUtilTest {

    @Mock
    private ChiefdomRepository chiefdomRepository;

    @Mock
    private DistrictRepository districtRepository;

    @Mock
    private DivisionRepository divisionRepository;

    @Mock
    private UserDistrictRepository userDistrictRepository;

    @Mock
    private UserChiefdomRepository userChiefdomRepository;

    @Mock
    private UserDivisionRepository userDivisionRepository;

    @InjectMocks
    private GeoEnrichmentUtil geoEnrichmentUtil;

    @Test
    void enrichFromVillagesShouldReturnWhenResponseIsNull() {
        geoEnrichmentUtil.enrichFromVillages(null);
        verify(districtRepository, never()).findAllById(org.mockito.ArgumentMatchers.anyIterable());
        verify(chiefdomRepository, never()).findAllById(org.mockito.ArgumentMatchers.anyIterable());
    }

    @Test
    void enrichFromVillagesShouldPopulateDistrictAndChiefdomFromRepositories() {
        UserResponseDTO response = new UserResponseDTO();
        VillageDTO village = mock(VillageDTO.class);
        when(village.getDistrictId()).thenReturn(1L);
        when(village.getChiefdomId()).thenReturn(10L);
        response.setVillages(List.of(village));

        District district = mock(District.class);
        when(district.getId()).thenReturn(1L);
        when(district.getName()).thenReturn("District A");
        when(district.getCode()).thenReturn("D-A");
        when(district.getTenantId()).thenReturn(11L);
        when(district.getCountryId()).thenReturn(100L);
        when(districtRepository.findAllById(org.mockito.ArgumentMatchers.anyIterable()))
                .thenReturn(List.of(district));

        Chiefdom chiefdom = mock(Chiefdom.class);
        when(chiefdom.getId()).thenReturn(10L);
        when(chiefdom.getName()).thenReturn("Chiefdom A");
        when(chiefdom.getCode()).thenReturn("C-A");
        when(chiefdom.getTenantId()).thenReturn(21L);
        when(chiefdom.getDistrictId()).thenReturn(1L);
        when(chiefdom.getCountryId()).thenReturn(100L);
        when(chiefdomRepository.findAllById(org.mockito.ArgumentMatchers.anyIterable()))
                .thenReturn(List.of(chiefdom));

        geoEnrichmentUtil.enrichFromVillages(response);

        List<DistrictSummaryDTO> districts = response.getDistricts();
        List<ChiefdomSummaryDTO> chiefdoms = response.getChiefdoms();

        assertNotNull(districts);
        assertNotNull(chiefdoms);
        assertEquals(1, districts.size());
        assertEquals(1L, districts.get(0).getId());
        assertEquals("District A", districts.get(0).getName());
        assertEquals(1, chiefdoms.size());
        assertEquals(10L, chiefdoms.get(0).getId());
        assertEquals("Chiefdom A", chiefdoms.get(0).getName());
        assertEquals("District A", chiefdoms.get(0).getDistrictName());
    }

    @Test
    void enrichFromVillagesShouldUseDistrictFallbackWhenDistrictRepositoryReturnsEmpty() {
        UserResponseDTO response = new UserResponseDTO();
        VillageDTO village = mock(VillageDTO.class);
        when(village.getDistrictId()).thenReturn(2L);
        when(village.getChiefdomId()).thenReturn(null);
        when(village.getCountryId()).thenReturn(200L);
        response.setVillages(List.of(village));

        when(districtRepository.findAllById(org.mockito.ArgumentMatchers.anyIterable()))
                .thenReturn(Collections.emptyList());

        geoEnrichmentUtil.enrichFromVillages(response);

        List<DistrictSummaryDTO> districts = response.getDistricts();
        assertNotNull(districts);
        assertEquals(1, districts.size());
        assertEquals(2L, districts.get(0).getId());
        assertNull(districts.get(0).getName());
        assertEquals(200L, districts.get(0).getCountryId());
        verify(chiefdomRepository, never()).findAllById(org.mockito.ArgumentMatchers.anyIterable());
    }

    @Test
    void enrichFromVillagesShouldUseChiefdomFallbackWhenChiefdomRepositoryReturnsEmpty() {
        UserResponseDTO response = new UserResponseDTO();
        VillageDTO village = mock(VillageDTO.class);
        when(village.getDistrictId()).thenReturn(3L);
        when(village.getChiefdomId()).thenReturn(30L);
        when(village.getCountryId()).thenReturn(300L);
        response.setVillages(List.of(village));

        District district = mock(District.class);
        when(district.getId()).thenReturn(3L);
        when(district.getName()).thenReturn("District B");
        when(district.getCode()).thenReturn("D-B");
        when(district.getTenantId()).thenReturn(33L);
        when(district.getCountryId()).thenReturn(300L);
        when(districtRepository.findAllById(org.mockito.ArgumentMatchers.anyIterable()))
                .thenReturn(List.of(district));
        when(chiefdomRepository.findAllById(org.mockito.ArgumentMatchers.anyIterable()))
                .thenReturn(Collections.emptyList());

        geoEnrichmentUtil.enrichFromVillages(response);

        List<ChiefdomSummaryDTO> chiefdoms = response.getChiefdoms();
        assertNotNull(chiefdoms);
        assertEquals(1, chiefdoms.size());
        assertEquals(30L, chiefdoms.get(0).getId());
        assertNull(chiefdoms.get(0).getName());
        assertEquals(3L, chiefdoms.get(0).getDistrictId());
        assertEquals(300L, chiefdoms.get(0).getCountryId());
    }

    @Test
    void enrichFromVillagesShouldMergeWithExistingChiefdomsFromUserAssignments() {
        UserResponseDTO response = new UserResponseDTO();
        response.setId(700L);
        ChiefdomSummaryDTO assignedChiefdom = new ChiefdomSummaryDTO(4L, "NAGESHWARI", "NS", 7L, 2L, 1L);
        assignedChiefdom.setDistrictName("KURIGRAM");
        response.setChiefdoms(List.of(assignedChiefdom));

        VillageDTO village = mock(VillageDTO.class);
        when(village.getDistrictId()).thenReturn(1L);
        when(village.getChiefdomId()).thenReturn(3L);
        response.setVillages(List.of(village));

        District district = mock(District.class);
        when(district.getId()).thenReturn(1L);
        when(district.getName()).thenReturn("LALMONIRHAT");
        when(district.getCode()).thenReturn("52");
        when(district.getTenantId()).thenReturn(4L);
        when(district.getCountryId()).thenReturn(1L);
        when(districtRepository.findAllById(org.mockito.ArgumentMatchers.anyIterable()))
                .thenReturn(List.of(district));

        Chiefdom chiefdom = mock(Chiefdom.class);
        when(chiefdom.getId()).thenReturn(3L);
        when(chiefdom.getName()).thenReturn("HATIBANDHA");
        when(chiefdom.getCode()).thenReturn("HB");
        when(chiefdom.getTenantId()).thenReturn(6L);
        when(chiefdom.getDistrictId()).thenReturn(1L);
        when(chiefdom.getCountryId()).thenReturn(1L);
        when(chiefdomRepository.findAllById(org.mockito.ArgumentMatchers.anyIterable()))
                .thenReturn(List.of(chiefdom));

        geoEnrichmentUtil.enrichFromVillages(response);

        List<ChiefdomSummaryDTO> chiefdoms = response.getChiefdoms();
        assertNotNull(chiefdoms);
        assertEquals(2, chiefdoms.size());
        assertEquals(4L, chiefdoms.get(0).getId());
        assertEquals("NAGESHWARI", chiefdoms.get(0).getName());
        assertEquals(3L, chiefdoms.get(1).getId());
        assertEquals("HATIBANDHA", chiefdoms.get(1).getName());
    }

    @Test
    void enrichFromUserAssignmentsShouldIncludeChiefdomWithoutMatchingVillages() {
        UserResponseDTO response = new UserResponseDTO();
        response.setId(700L);
        VillageDTO village = mock(VillageDTO.class);
        when(village.getDistrictId()).thenReturn(1L);
        when(village.getChiefdomId()).thenReturn(3L);
        response.setVillages(List.of(village));

        UserChiefdom userChiefdomA = new UserChiefdom();
        userChiefdomA.setUserId(700L);
        userChiefdomA.setChiefdomId(3L);
        UserChiefdom userChiefdomB = new UserChiefdom();
        userChiefdomB.setUserId(700L);
        userChiefdomB.setChiefdomId(4L);
        when(userChiefdomRepository.findByUserIdInAndIsDeletedFalseAndIsActiveTrue(List.of(700L)))
                .thenReturn(List.of(userChiefdomA, userChiefdomB));
        when(userDistrictRepository.findByUserIdInAndIsDeletedFalseAndIsActiveTrue(List.of(700L)))
                .thenReturn(Collections.emptyList());
        when(userDivisionRepository.findByUserIdInAndIsDeletedFalseAndIsActiveTrue(List.of(700L)))
                .thenReturn(Collections.emptyList());

        District district1 = mock(District.class);
        when(district1.getId()).thenReturn(1L);
        when(district1.getName()).thenReturn("LALMONIRHAT");
        when(district1.getCode()).thenReturn("52");
        when(district1.getTenantId()).thenReturn(4L);
        when(district1.getCountryId()).thenReturn(1L);
        when(districtRepository.findAllById(org.mockito.ArgumentMatchers.anyIterable()))
                .thenReturn(List.of(district1));

        Chiefdom chiefdomA = mock(Chiefdom.class);
        when(chiefdomA.getId()).thenReturn(3L);
        when(chiefdomA.getName()).thenReturn("HATIBANDHA");
        when(chiefdomA.getCode()).thenReturn("HB");
        when(chiefdomA.getTenantId()).thenReturn(6L);
        when(chiefdomA.getDistrictId()).thenReturn(1L);
        when(chiefdomA.getCountryId()).thenReturn(1L);
        Chiefdom chiefdomB = mock(Chiefdom.class);
        when(chiefdomB.getId()).thenReturn(4L);
        when(chiefdomB.getName()).thenReturn("NAGESHWARI");
        when(chiefdomB.getCode()).thenReturn("NS");
        when(chiefdomB.getTenantId()).thenReturn(7L);
        when(chiefdomB.getDistrictId()).thenReturn(2L);
        when(chiefdomB.getCountryId()).thenReturn(1L);
        when(chiefdomRepository.findAllById(org.mockito.ArgumentMatchers.anyIterable()))
                .thenReturn(List.of(chiefdomA, chiefdomB));

        geoEnrichmentUtil.enrichFromUserAssignments(List.of(response));

        List<ChiefdomSummaryDTO> chiefdoms = response.getChiefdoms();
        assertNotNull(chiefdoms);
        assertEquals(2, chiefdoms.size());
        assertEquals(3L, chiefdoms.get(0).getId());
        assertEquals(4L, chiefdoms.get(1).getId());
        assertEquals("NAGESHWARI", chiefdoms.get(1).getName());
    }

    @Test
    void enrichFromUserAssignmentsShouldPopulateDivisionsFromUserDivision() {
        UserResponseDTO response = new UserResponseDTO();
        response.setId(800L);

        UserDivision userDivision = new UserDivision();
        userDivision.setUserId(800L);
        userDivision.setDivisionId(5L);
        when(userDivisionRepository.findByUserIdInAndIsDeletedFalseAndIsActiveTrue(List.of(800L)))
                .thenReturn(List.of(userDivision));
        when(userDistrictRepository.findByUserIdInAndIsDeletedFalseAndIsActiveTrue(List.of(800L)))
                .thenReturn(Collections.emptyList());
        when(userChiefdomRepository.findByUserIdInAndIsDeletedFalseAndIsActiveTrue(List.of(800L)))
                .thenReturn(Collections.emptyList());

        Division division = mock(Division.class);
        when(division.getId()).thenReturn(5L);
        when(division.getName()).thenReturn("Dhaka");
        when(division.getCode()).thenReturn("DHK");
        when(division.getTenantId()).thenReturn(9L);
        when(division.getCountryId()).thenReturn(1L);
        when(divisionRepository.findAllById(org.mockito.ArgumentMatchers.anyIterable()))
                .thenReturn(List.of(division));

        geoEnrichmentUtil.enrichFromUserAssignments(List.of(response));

        assertNotNull(response.getDivisions());
        assertEquals(1, response.getDivisions().size());
        assertEquals(5L, response.getDivisions().get(0).getId());
        assertEquals("Dhaka", response.getDivisions().get(0).getName());
        assertEquals("DHK", response.getDivisions().get(0).getCode());
    }
}
