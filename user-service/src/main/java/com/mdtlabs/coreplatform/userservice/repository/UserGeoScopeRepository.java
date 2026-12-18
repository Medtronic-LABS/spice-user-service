package com.mdtlabs.coreplatform.userservice.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;

/**
 * Native queries to resolve geographic associations for user scope checks.
 */
@Repository
public interface UserGeoScopeRepository extends JpaRepository<User, Long> {

    String USER_GEO_IDS = """
            SELECT DISTINCT geo.district_id, geo.chiefdom_id FROM (
                SELECT ud.district_id, CAST(NULL AS bigint) AS chiefdom_id
                FROM user_district ud
                WHERE ud.user_id = :userId AND ud.is_deleted = false AND ud.is_active = true
                UNION
                SELECT CAST(NULL AS bigint), uc.chiefdom_id
                FROM user_chiefdom uc
                WHERE uc.user_id = :userId AND uc.is_deleted = false AND uc.is_active = true
                UNION
                SELECT v.district_id, v.chiefdom_id
                FROM user_village uv
                JOIN village v ON v.id = uv.village_id
                WHERE uv.user_id = :userId AND v.is_deleted = false AND v.is_active = true
                    AND uv.is_deleted = false AND uv.is_active = true
                UNION
                SELECT b.district_id, b.chiefdom_id
                FROM user_branch ub
                JOIN branch b ON b.id = ub.branch_id
                WHERE ub.user_id = :userId AND ub.is_deleted = false AND ub.is_active = true
                UNION
                SELECT d.id, CAST(NULL AS bigint)
                FROM user_organization uo
                JOIN organization o ON o.id = uo.organization_id
                JOIN district d ON d.tenant_id = o.id
                WHERE uo.user_id = :userId AND o.form_name = 'district' AND o.is_deleted = false AND o.is_active = true
                UNION
                SELECT c.district_id, c.id
                FROM user_organization uo
                JOIN organization o ON o.id = uo.organization_id
                JOIN chiefdom c ON c.tenant_id = o.id
                WHERE uo.user_id = :userId AND o.form_name = 'chiefdom' AND o.is_deleted = false AND o.is_active = true
                UNION
                SELECT hf.district_id, hf.chiefdom_id
                FROM user_organization uo
                JOIN organization o ON o.id = uo.organization_id
                JOIN health_facility hf ON hf.tenant_id = o.id
                WHERE uo.user_id = :userId AND o.form_name = 'healthfacility' AND o.is_deleted = false AND o.is_active = true
                UNION
                SELECT c.district_id, c.id
                FROM "user" u
                JOIN organization o ON o.id = u.tenant_id
                JOIN chiefdom c ON c.tenant_id = o.id
                WHERE u.id = :userId AND o.form_name = 'chiefdom' AND o.is_deleted = false AND o.is_active = true
                UNION
                SELECT hf.district_id, hf.chiefdom_id
                FROM "user" u
                JOIN organization o ON o.id = u.tenant_id
                JOIN health_facility hf ON hf.tenant_id = o.id
                WHERE u.id = :userId AND o.form_name = 'healthfacility' AND o.is_deleted = false AND o.is_active = true
                AND hf.is_deleted = false AND hf.is_active = true
            ) geo
            WHERE geo.district_id IS NOT NULL OR geo.chiefdom_id IS NOT NULL
            """;

    String HEALTH_FACILITY_GEO = """
            SELECT hf.district_id, hf.chiefdom_id
            FROM health_facility hf
            WHERE hf.id = :healthFacilityId AND hf.is_deleted = false AND hf.is_active = true
            """;

    @Query(value = USER_GEO_IDS, nativeQuery = true)
    List<Object[]> findUserGeoIds(@Param("userId") Long userId);

    /** Like {@link #HEALTH_FACILITY_GEO} but also for an inactive facility (UHIS-3796: activating one). */
    String HEALTH_FACILITY_GEO_ANY_STATE = """
            SELECT hf.district_id, hf.chiefdom_id
            FROM health_facility hf
            WHERE hf.id = :healthFacilityId AND hf.is_deleted = false
            """;

    @Query(value = HEALTH_FACILITY_GEO_ANY_STATE, nativeQuery = true)
    List<Object[]> findHealthFacilityGeoInAnyState(@Param("healthFacilityId") Long healthFacilityId);

    @Query(value = HEALTH_FACILITY_GEO, nativeQuery = true)
    List<Object[]> findHealthFacilityGeo(@Param("healthFacilityId") Long healthFacilityId);
}
