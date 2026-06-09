package com.mdtlabs.coreplatform.userservice.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.District;

/**
 * Read-only repository for District (Phase 3: resolve district name for user-district DTOs).
 */
@Repository
public interface DistrictRepository extends JpaRepository<District, Long> {

    String ACTIVE_DISTRICT_BY_COUNTRY_AND_OPTIONAL_DIVISION_WHERE =
            " WHERE d.countryId = :countryId "
                    + " AND (:divisionId IS NULL OR d.divisionId = :divisionId) "
                    + " AND d.isDeleted = false AND d.isActive = true ";

    @Query("SELECT d FROM District d" + ACTIVE_DISTRICT_BY_COUNTRY_AND_OPTIONAL_DIVISION_WHERE
            + " ORDER BY d.name ASC")
    List<District> findActiveDistrictsByCountryAndDivision(@Param(Constants.COUNTRY_ID) Long countryId,
                                                           @Param("divisionId") Long divisionId);

    @Query("SELECT d FROM District d" + ACTIVE_DISTRICT_BY_COUNTRY_AND_OPTIONAL_DIVISION_WHERE
            + " AND d.id IN :districtIds ORDER BY d.name ASC")
    List<District> findActiveDistrictsByCountryAndDivisionAndIdIn(
            @Param(Constants.COUNTRY_ID) Long countryId,
            @Param("divisionId") Long divisionId,
            @Param("districtIds") Collection<Long> districtIds);

    String ACTIVE_DISTRICT_BY_DIVISION_WHERE =
            " WHERE d.divisionId = :divisionId "
                    + " AND d.isDeleted = false AND d.isActive = true ";

    @Query("SELECT d FROM District d" + ACTIVE_DISTRICT_BY_DIVISION_WHERE + " ORDER BY d.name ASC")
    List<District> findActiveDistrictsByDivisionId(@Param("divisionId") Long divisionId);

    @Query("SELECT d FROM District d" + ACTIVE_DISTRICT_BY_DIVISION_WHERE
            + " AND d.id IN :districtIds ORDER BY d.name ASC")
    List<District> findActiveDistrictsByDivisionIdAndIdIn(
            @Param("divisionId") Long divisionId,
            @Param("districtIds") Collection<Long> districtIds);

    String ACTIVE_DISTRICT_BY_DIVISION_IN_WHERE =
            " WHERE d.divisionId IN :divisionIds "
                    + " AND d.isDeleted = false AND d.isActive = true ";

    @Query("SELECT d FROM District d" + ACTIVE_DISTRICT_BY_DIVISION_IN_WHERE + " ORDER BY d.name ASC")
    List<District> findActiveDistrictsByDivisionIdIn(@Param("divisionIds") Collection<Long> divisionIds);

    @Query("SELECT d FROM District d" + ACTIVE_DISTRICT_BY_DIVISION_IN_WHERE
            + " AND d.id IN :districtIds ORDER BY d.name ASC")
    List<District> findActiveDistrictsByDivisionIdInAndIdIn(
            @Param("divisionIds") Collection<Long> divisionIds,
            @Param("districtIds") Collection<Long> districtIds);

    @Query("SELECT d FROM District d WHERE d.id IN :districtIds "
            + " AND d.isDeleted = false AND d.isActive = true ORDER BY d.name ASC")
    List<District> findActiveDistrictsByIdIn(@Param("districtIds") Collection<Long> districtIds);
}
