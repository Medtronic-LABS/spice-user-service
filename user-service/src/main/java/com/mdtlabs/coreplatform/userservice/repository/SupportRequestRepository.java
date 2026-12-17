package com.mdtlabs.coreplatform.userservice.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.userservice.model.SupportRequest;

/**
 * <p>
 * Repository for {@link SupportRequest}: requests sent to the support team (UHIS-3757).
 * </p>
 */
@Repository
public interface SupportRequestRepository extends JpaRepository<SupportRequest, Long> {

    /**
     * The tenant of a facility the user belongs to: the facility's organization is one of the
     * user's organizations ({@code user_organization}) or the user's own tenant.
     */
    String USER_HEALTH_FACILITY_TENANT = """
            SELECT hf.tenant_id
            FROM health_facility hf
            WHERE hf.id = :healthFacilityId AND hf.is_deleted = false AND hf.is_active = true
            AND (EXISTS (SELECT 1 FROM user_organization uo
                         WHERE uo.user_id = :userId AND uo.organization_id = hf.tenant_id)
                 OR EXISTS (SELECT 1 FROM "user" u
                            WHERE u.id = :userId AND u.tenant_id = hf.tenant_id))
            """;

    /**
     * The request sent with this request id, if any (retry check).
     *
     * @param requestId the app-generated request id
     * @return the saved row, or null
     */
    SupportRequest findByRequestId(UUID requestId);

    /**
     * @param ticketRef a candidate ticket reference
     * @return whether it is already taken
     */
    boolean existsByTicketRef(String ticketRef);

    /**
     * The tenant of the given facility when it belongs to the user; empty otherwise.
     *
     * @param userId           the signed-in user id
     * @param healthFacilityId the facility named in the request
     * @return a single tenant id, or empty when the facility is not the user's
     */
    @Query(value = USER_HEALTH_FACILITY_TENANT, nativeQuery = true)
    List<Long> findUserHealthFacilityTenant(@Param("userId") Long userId,
                                            @Param("healthFacilityId") Long healthFacilityId);
}
