package com.mdtlabs.coreplatform.userservice.model;

import java.util.List;

import com.mdtlabs.coreplatform.commonservice.common.model.dto.HealthFacilityRequestDTO;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * The facility sent to admin-service when a facility is checked and created, with the dashboard KPIs, service
 * recipients and tele support items unchecked on Create Health Facility (UHIS-4058). Only admin-service's verify and
 * create calls are typed with this class, so other services keep getting the plain facility.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class HealthFacilityWithItemsRequestDTO extends HealthFacilityRequestDTO {

    /** Keys of the unchecked items. Null (an older page) keeps every item on. */
    private List<String> unselectedItems;
}
