package com.mdtlabs.coreplatform.userservice.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Chiefdom;

/**
 * Read-only repository for Chiefdom (Phase 3: resolve chiefdom/upazila name for user-chiefdom DTOs).
 */
@Repository
public interface ChiefdomRepository extends JpaRepository<Chiefdom, Long> {

    String ACTIVE_CHIEFDOM_BY_COUNTRY_AND_OPTIONAL_DIVISION_DISTRICT =
            "SELECT c FROM Chiefdom c, District d "
                    + "WHERE c.districtId = d.id "
                    + "AND c.countryId = :" + Constants.COUNTRY_ID + " "
                    + "AND d.countryId = :" + Constants.COUNTRY_ID + " "
                    + "AND c.isDeleted = false AND c.isActive = true "
                    + "AND d.isDeleted = false AND d.isActive = true "
                    + "AND (:divisionId IS NULL OR d.divisionId = :divisionId) "
                    + "AND (:" + Constants.DISTRICT_ID + " IS NULL OR c.districtId = :" + Constants.DISTRICT_ID + ") ";

    @Query(ACTIVE_CHIEFDOM_BY_COUNTRY_AND_OPTIONAL_DIVISION_DISTRICT + "ORDER BY c.name ASC")
    List<Chiefdom> findActiveChiefdomsByCountryAndOptionalDivisionAndDistrict(
            @Param(Constants.COUNTRY_ID) Long countryId,
            @Param("divisionId") Long divisionId,
            @Param(Constants.DISTRICT_ID) Long districtId);

    @Query(ACTIVE_CHIEFDOM_BY_COUNTRY_AND_OPTIONAL_DIVISION_DISTRICT
            + "AND c.id IN :chiefdomIds ORDER BY c.name ASC")
    List<Chiefdom> findActiveChiefdomsByCountryAndOptionalDivisionAndDistrictAndIdIn(
            @Param(Constants.COUNTRY_ID) Long countryId,
            @Param("divisionId") Long divisionId,
            @Param(Constants.DISTRICT_ID) Long districtId,
            @Param("chiefdomIds") Collection<Long> chiefdomIds);

    String ACTIVE_CHIEFDOM_BY_DISTRICT_WHERE =
            " WHERE c.districtId = :" + Constants.DISTRICT_ID + " "
                    + " AND c.isDeleted = false AND c.isActive = true ";

    @Query("SELECT c FROM Chiefdom c" + ACTIVE_CHIEFDOM_BY_DISTRICT_WHERE + " ORDER BY c.name ASC")
    List<Chiefdom> findActiveChiefdomsByDistrictId(@Param(Constants.DISTRICT_ID) Long districtId);

    @Query("SELECT c FROM Chiefdom c" + ACTIVE_CHIEFDOM_BY_DISTRICT_WHERE
            + " AND c.id IN :chiefdomIds ORDER BY c.name ASC")
    List<Chiefdom> findActiveChiefdomsByDistrictIdAndIdIn(
            @Param(Constants.DISTRICT_ID) Long districtId,
            @Param("chiefdomIds") Collection<Long> chiefdomIds);

    @Query("SELECT c FROM Chiefdom c WHERE c.districtId IN :districtIds "
            + " AND c.isDeleted = false AND c.isActive = true ORDER BY c.name ASC")
    List<Chiefdom> findActiveChiefdomsByDistrictIdIn(@Param("districtIds") Collection<Long> districtIds);

    @Query("SELECT c FROM Chiefdom c WHERE c.districtId IN :districtIds "
            + " AND c.isDeleted = false AND c.isActive = true "
            + " AND c.id IN :chiefdomIds ORDER BY c.name ASC")
    List<Chiefdom> findActiveChiefdomsByDistrictIdInAndIdIn(
            @Param("districtIds") Collection<Long> districtIds,
            @Param("chiefdomIds") Collection<Long> chiefdomIds);

    List<Chiefdom> findByIdInAndIsDeletedFalse(Collection<Long> ids);

}
