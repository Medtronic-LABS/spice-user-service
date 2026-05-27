package com.mdtlabs.coreplatform.userservice.repository.specification;

import java.util.Collection;

import lombok.Builder;
import lombok.Value;

/**
 * Filter criteria for report branch queries (role scope + optional geo filters).
 */
@Value
@Builder
public class BranchReportFilterCriteria {

    Long countryId;
    Long divisionId;
    Long districtId;
    Long upazilaId;
    /** When non-null, only these branch IDs are returned (AM / DM user assignments). */
    Collection<Long> branchIds;
}
