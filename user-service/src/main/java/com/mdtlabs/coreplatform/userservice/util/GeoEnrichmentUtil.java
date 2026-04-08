package com.mdtlabs.coreplatform.userservice.util;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.mdtlabs.coreplatform.commonservice.common.model.dto.ChiefdomSummaryDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.DistrictSummaryDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserResponseDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.VillageDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.District;
import com.mdtlabs.coreplatform.userservice.repository.ChiefdomRepository;
import com.mdtlabs.coreplatform.userservice.repository.DistrictRepository;

/**
 * Shared utility for enriching district and chiefdom summaries from village assignments.
 */
@Component
public class GeoEnrichmentUtil {

    private final ChiefdomRepository chiefdomRepository;
    private final DistrictRepository districtRepository;

    public GeoEnrichmentUtil(ChiefdomRepository chiefdomRepository, DistrictRepository districtRepository) {
        this.chiefdomRepository = chiefdomRepository;
        this.districtRepository = districtRepository;
    }

    public void enrichFromVillages(UserResponseDTO response) {
        if (response == null) {
            return;
        }
        List<VillageDTO> villages = response.getVillages();
        if (Objects.isNull(villages) || villages.isEmpty()) {
            return;
        }

        Set<Long> chiefdomIds = villages.stream()
                .map(VillageDTO::getChiefdomId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Set<Long> districtIds = villages.stream()
                .map(VillageDTO::getDistrictId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Map<Long, District> districtMap = districtIds.isEmpty()
                ? new HashMap<>()
                : districtRepository.findAllById(districtIds).stream()
                .collect(Collectors.toMap(District::getId, district -> district));

        if (!districtMap.isEmpty()) {
            List<DistrictSummaryDTO> districts = districtMap.values().stream()
                    .map(district -> {
                        DistrictSummaryDTO dto = new DistrictSummaryDTO(district.getId(), district.getName(),
                                district.getCode(), district.getTenantId(), district.getCountryId());
                        dto.setStatus(district.getStatus());
                        dto.setUpdatedAt(district.getUpdatedAt());
                        return dto;
                    })
                    .toList();
            response.setDistricts(districts);
        } else if (!districtIds.isEmpty()) {
            Map<Long, VillageDTO> firstByDistrict = new LinkedHashMap<>();
            for (VillageDTO village : villages) {
                if (village.getDistrictId() != null) {
                    firstByDistrict.putIfAbsent(village.getDistrictId(), village);
                }
            }
            List<DistrictSummaryDTO> districts = firstByDistrict.values().stream()
                    .map(village -> new DistrictSummaryDTO(village.getDistrictId(), null, null,
                            null, village.getCountryId()))
                    .toList();
            response.setDistricts(districts);
        }

        if (!chiefdomIds.isEmpty()) {
            List<ChiefdomSummaryDTO> chiefdoms = chiefdomRepository.findAllById(chiefdomIds)
                    .stream()
                    .map(chiefdom -> {
                        ChiefdomSummaryDTO dto = new ChiefdomSummaryDTO(chiefdom.getId(), chiefdom.getName(),
                                chiefdom.getCode(), chiefdom.getTenantId(), chiefdom.getDistrictId(),
                                chiefdom.getCountryId());
                        District parentDistrict = districtMap.get(chiefdom.getDistrictId());
                        if (parentDistrict != null) {
                            dto.setDistrictName(parentDistrict.getName());
                            dto.setDistrictTenantId(parentDistrict.getTenantId());
                        }
                        return dto;
                    })
                    .toList();
            if (chiefdoms.isEmpty()) {
                Map<Long, VillageDTO> firstByChiefdom = new LinkedHashMap<>();
                for (VillageDTO village : villages) {
                    if (village.getChiefdomId() != null) {
                        firstByChiefdom.putIfAbsent(village.getChiefdomId(), village);
                    }
                }
                chiefdoms = firstByChiefdom.values().stream()
                        .map(village -> new ChiefdomSummaryDTO(village.getChiefdomId(), null, null,
                                null, village.getDistrictId(), village.getCountryId()))
                        .toList();
            }
            response.setChiefdoms(chiefdoms);
        }
    }
}
