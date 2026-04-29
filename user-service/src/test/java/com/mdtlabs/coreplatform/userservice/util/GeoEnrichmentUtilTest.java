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
import com.mdtlabs.coreplatform.userservice.repository.ChiefdomRepository;
import com.mdtlabs.coreplatform.userservice.repository.DistrictRepository;

@ExtendWith(MockitoExtension.class)
class GeoEnrichmentUtilTest {

    @Mock
    private ChiefdomRepository chiefdomRepository;

    @Mock
    private DistrictRepository districtRepository;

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
}
