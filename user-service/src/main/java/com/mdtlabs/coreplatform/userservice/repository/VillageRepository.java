package com.mdtlabs.coreplatform.userservice.repository;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.Village;

/**
 * <p>
 * This is the repository class for communicate link between server side and
 * database. This class used to perform all the Village module action in database.
 * In query annotation (nativeQuery = true) the below query perform like SQL.
 * Otherwise its perform like HQL default value for nativeQuery FALSE
 * </p>
 *
 * @author Karthick M
 * @since Jan 11, 2024
 */
@Repository
public interface VillageRepository extends JpaRepository<Village, Long> {

    String GET_HEALTH_FACILITY_IDS_BY_VILLAGE = "select v.id as id, hfv.health_facility_id as healthFacilityId from village v join health_facility_village hfv on v.id=hfv.village_id where v.id in (:ids)";

    String GET_ACTIVE_VILLAGES_BY_USER_IDS =
            "SELECT uv.user_id AS userId, v.id AS id, v.name AS name, v.code AS code, "
            + "v.chiefdom_id AS chiefdomId, v.district_id AS districtId, v.country_id AS countryId, "
            + "v.member_sequence AS memberSequence, v.household_sequence AS householdSequence "
            + "FROM user_village uv "
            + "JOIN village v ON v.id = uv.village_id "
            + "WHERE uv.user_id IN (:userIds) AND v.is_deleted = false AND v.is_active = true "
            + "AND uv.is_deleted = false AND uv.is_active = true "
            + "ORDER BY v.name";

    /**
     * <p>
     * Retrieves a list of villages based on the provided criteria.
     * This method filters villages by their IDs, deletion status, and activation status.
     * It is particularly useful for fetching villages that are active, not deleted, and match a set of specific IDs.
     * </p>
     *
     * @param linkedVillageIds A list of village IDs to filter the villages by.
     * @param isDeleted        A boolean flag indicating if the villages to be found should be marked as deleted.
     * @param isActive         A boolean flag indicating if the villages to be found should be marked as active.
     * @return List<Village> A list of villages that match the given criteria.
     */
    List<Village> findByIdInAndIsDeletedAndIsActive(List<Long> linkedVillageIds, boolean isDeleted, boolean isActive);

    /**
     * Get village health facility id and id from given id.
     *
     * @param ids
     * @return List<Map<String, Long>>
     */
    @Query(value = GET_HEALTH_FACILITY_IDS_BY_VILLAGE, nativeQuery = true)
    List<Map<String, Long>> getHealthFacilityIdByIds(Set<Long> ids);

    /**
     * Returns active villages linked to the given users via user_village.
     */
    @Query(value = GET_ACTIVE_VILLAGES_BY_USER_IDS, nativeQuery = true)
    List<Map<String, Object>> findActiveVillagesByUserIds(@Param("userIds") Collection<Long> userIds);
}
