package com.mdtlabs.coreplatform.userservice.util;

import java.util.ArrayList;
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
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Chiefdom;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.District;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.UserChiefdom;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.UserDistrict;
import com.mdtlabs.coreplatform.userservice.repository.ChiefdomRepository;
import com.mdtlabs.coreplatform.userservice.repository.DistrictRepository;
import com.mdtlabs.coreplatform.userservice.repository.UserChiefdomRepository;
import com.mdtlabs.coreplatform.userservice.repository.UserDistrictRepository;

/**
 * Shared utility for enriching district and chiefdom summaries from village assignments.
 */
@Component
public class GeoEnrichmentUtil {

    private final ChiefdomRepository chiefdomRepository;
    private final DistrictRepository districtRepository;
    private final UserDistrictRepository userDistrictRepository;
    private final UserChiefdomRepository userChiefdomRepository;

    public GeoEnrichmentUtil(ChiefdomRepository chiefdomRepository, DistrictRepository districtRepository,
                             UserDistrictRepository userDistrictRepository, UserChiefdomRepository userChiefdomRepository) {
        this.chiefdomRepository = chiefdomRepository;
        this.districtRepository = districtRepository;
        this.userDistrictRepository = userDistrictRepository;
        this.userChiefdomRepository = userChiefdomRepository;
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
            mergeDistricts(response, districts);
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
            mergeDistricts(response, districts);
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
            mergeChiefdoms(response, chiefdoms);
        }
    }

    private void mergeDistricts(UserResponseDTO response, List<DistrictSummaryDTO> derived) {
        if (derived == null || derived.isEmpty()) {
            return;
        }
        List<DistrictSummaryDTO> existing = response.getDistricts();
        if (existing == null || existing.isEmpty()) {
            response.setDistricts(derived);
            return;
        }
        Map<Long, DistrictSummaryDTO> merged = new LinkedHashMap<>();
        existing.stream()
                .filter(district -> district != null && district.getId() != null)
                .forEach(district -> merged.put(district.getId(), district));
        derived.stream()
                .filter(district -> district != null && district.getId() != null)
                .forEach(district -> merged.putIfAbsent(district.getId(), district));
        response.setDistricts(new ArrayList<>(merged.values()));
    }

    private void mergeChiefdoms(UserResponseDTO response, List<ChiefdomSummaryDTO> derived) {
        if (derived == null || derived.isEmpty()) {
            return;
        }
        List<ChiefdomSummaryDTO> existing = response.getChiefdoms();
        if (existing == null || existing.isEmpty()) {
            response.setChiefdoms(derived);
            return;
        }
        Map<Long, ChiefdomSummaryDTO> merged = new LinkedHashMap<>();
        existing.stream()
                .filter(chiefdom -> chiefdom != null && chiefdom.getId() != null)
                .forEach(chiefdom -> merged.put(chiefdom.getId(), chiefdom));
        derived.stream()
                .filter(chiefdom -> chiefdom != null && chiefdom.getId() != null)
                .forEach(chiefdom -> merged.putIfAbsent(chiefdom.getId(), chiefdom));
        response.setChiefdoms(new ArrayList<>(merged.values()));
    }

    /**
     * Enrich district/chiefdom summaries for a user list from explicit user assignments,
     * with fallback IDs derived from villages and branches already present in response.
     */
    public void enrichFromUserAssignments(List<UserResponseDTO> responses) {
        if (responses == null || responses.isEmpty()) {
            return;
        }
        List<Long> userIds = responses.stream()
                .map(UserResponseDTO::getId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (userIds.isEmpty()) {
            return;
        }

        Map<Long, Set<Long>> districtIdsByUserId = userDistrictRepository
                .findByUserIdInAndIsDeletedFalseAndIsActiveTrue(userIds)
                .stream()
                .collect(Collectors.groupingBy(UserDistrict::getUserId,
                        Collectors.mapping(UserDistrict::getDistrictId, Collectors.toSet())));

        Map<Long, Set<Long>> chiefdomIdsByUserId = userChiefdomRepository
                .findByUserIdInAndIsDeletedFalseAndIsActiveTrue(userIds)
                .stream()
                .collect(Collectors.groupingBy(UserChiefdom::getUserId,
                        Collectors.mapping(UserChiefdom::getChiefdomId, Collectors.toSet())));

        Set<Long> allDistrictIds = districtIdsByUserId.values().stream()
                .flatMap(Set::stream).filter(Objects::nonNull).collect(Collectors.toSet());
        Set<Long> allChiefdomIds = chiefdomIdsByUserId.values().stream()
                .flatMap(Set::stream).filter(Objects::nonNull).collect(Collectors.toSet());

        for (UserResponseDTO response : responses) {
            if (response == null || response.getId() == null) {
                continue;
            }
            Set<Long> userDistrictIds = districtIdsByUserId.getOrDefault(response.getId(), Set.of());
            Set<Long> userChiefdomIds = chiefdomIdsByUserId.getOrDefault(response.getId(), Set.of());

            if (response.getVillages() != null) {
                response.getVillages().forEach(village -> {
                    if (village.getDistrictId() != null) {
                        allDistrictIds.add(village.getDistrictId());
                    }
                    if (village.getChiefdomId() != null) {
                        allChiefdomIds.add(village.getChiefdomId());
                    }
                });
            }
            if (response.getBranches() != null) {
                response.getBranches().forEach(branch -> {
                    if (branch.getDistrictId() != null) {
                        allDistrictIds.add(branch.getDistrictId());
                    }
                    if (branch.getChiefdomId() != null) {
                        allChiefdomIds.add(branch.getChiefdomId());
                    }
                });
            }
            allDistrictIds.addAll(userDistrictIds);
            allChiefdomIds.addAll(userChiefdomIds);
        }

        Map<Long, District> districtMap = allDistrictIds.isEmpty()
                ? new HashMap<>()
                : districtRepository.findAllById(allDistrictIds).stream()
                .collect(Collectors.toMap(District::getId, district -> district));

        Map<Long, Chiefdom> chiefdomMap = allChiefdomIds.isEmpty()
                ? new HashMap<>()
                : chiefdomRepository.findAllById(allChiefdomIds).stream()
                .collect(Collectors.toMap(Chiefdom::getId, chiefdom -> chiefdom));

        for (UserResponseDTO response : responses) {
            if (response == null || response.getId() == null) {
                continue;
            }
            Set<Long> districtIds = new java.util.LinkedHashSet<>(districtIdsByUserId.getOrDefault(response.getId(), Set.of()));
            Set<Long> chiefdomIds = new java.util.LinkedHashSet<>(chiefdomIdsByUserId.getOrDefault(response.getId(), Set.of()));

            if (response.getVillages() != null) {
                response.getVillages().forEach(village -> {
                    if (village.getDistrictId() != null) {
                        districtIds.add(village.getDistrictId());
                    }
                    if (village.getChiefdomId() != null) {
                        chiefdomIds.add(village.getChiefdomId());
                    }
                });
            }
            if (response.getBranches() != null) {
                response.getBranches().forEach(branch -> {
                    if (branch.getDistrictId() != null) {
                        districtIds.add(branch.getDistrictId());
                    }
                    if (branch.getChiefdomId() != null) {
                        chiefdomIds.add(branch.getChiefdomId());
                    }
                });
            }

            if (!districtIds.isEmpty()) {
                List<DistrictSummaryDTO> districts = districtIds.stream()
                        .map(districtMap::get)
                        .filter(Objects::nonNull)
                        .map(district -> {
                            DistrictSummaryDTO dto = new DistrictSummaryDTO(district.getId(), district.getName(),
                                    district.getCode(), district.getTenantId(), district.getCountryId());
                            dto.setStatus(district.getStatus());
                            dto.setUpdatedAt(district.getUpdatedAt());
                            return dto;
                        })
                        .toList();
                response.setDistricts(districts);
            }

            if (!chiefdomIds.isEmpty()) {
                List<ChiefdomSummaryDTO> chiefdoms = chiefdomIds.stream()
                        .map(chiefdomMap::get)
                        .filter(Objects::nonNull)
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
                response.setChiefdoms(chiefdoms);
            }
        }
    }
}
