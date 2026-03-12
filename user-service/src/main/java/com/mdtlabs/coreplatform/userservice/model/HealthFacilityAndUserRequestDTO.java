package com.mdtlabs.coreplatform.userservice.model;

import java.util.List;
import java.util.Objects;

import com.mdtlabs.coreplatform.commonservice.common.model.dto.HealthFacilityRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Chiefdom;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Country;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Culture;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.District;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Timezone;

import lombok.Data;

@Data
public class HealthFacilityAndUserRequestDTO {

    
    private Long id;
    
    private String name;

    private String type;

    private String phuFocalPersonName;

    private String phuFocalPersonNumber;
    
    private String address;

    private District district;

    private Chiefdom chiefdom;

    private String cityName;

    private String latitude;

    private String longitude;

    private String postalCode;

    private String language;

    private List<Long> linkedVillageIds;

    private List<Long> linkedSupervisorIds;

    private List<UserWithSSRequestDTO> users;

    private Long parentTenantId;

    private Long tenantId;

    private String fhirId;

    private Country country;

    private List<Long> clinicalWorkflowIds;

    private List<Long> customizedWorkflowIds;

    private Timezone timezone;

    private Long communityId;

    private Culture cultureId;

    private List<String> appTypes;

    public HealthFacilityRequestDTO getHealthFacility() {
        HealthFacilityRequestDTO healthFacility = new HealthFacilityRequestDTO();
        healthFacility.setId(this.id);
        healthFacility.setName(this.name);
        healthFacility.setType(this.type);
        healthFacility.setPhuFocalPersonName(this.phuFocalPersonName);
        healthFacility.setPhuFocalPersonNumber(this.phuFocalPersonNumber);
        healthFacility.setAddress(this.address);
        healthFacility.setDistrict(this.district);
        healthFacility.setChiefdom(this.chiefdom);
        healthFacility.setCityName(this.cityName);
        healthFacility.setLatitude(this.latitude);
        healthFacility.setLongitude(this.longitude);
        healthFacility.setPostalCode(this.postalCode);
        healthFacility.setLanguage(this.language);
        healthFacility.setLinkedVillageIds(this.linkedVillageIds);
        healthFacility.setLinkedSupervisorIds(this.linkedSupervisorIds);
        healthFacility.setParentTenantId(this.parentTenantId);
        healthFacility.setTenantId(this.tenantId);
        healthFacility.setFhirId(this.fhirId);
        healthFacility.setCountry(this.country);
        healthFacility.setClinicalWorkflowIds(this.clinicalWorkflowIds);
        healthFacility.setCustomizedWorkflowIds(this.customizedWorkflowIds);
        healthFacility.setTimezone(this.timezone);
        healthFacility.setCommunityId(this.communityId);
        healthFacility.setCultureId(this.cultureId);
        healthFacility.setAppTypes(this.appTypes);
        if (this.users != null) {
            healthFacility.setUsers(this.users.stream()
                    .map(UserWithSSRequestDTO::getUser)
                    .filter(Objects::nonNull)
                    .toList());
        }
        return healthFacility;
    }

}
