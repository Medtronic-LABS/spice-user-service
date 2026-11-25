package com.mdtlabs.coreplatform.authservice.repository;

import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.District;

/**
 * <p>
 * Repository used at login to resolve the district code(s) a user's assigned villages belong to,
 * so a single-district user's {@code UserContextDTO.districtCode} can be populated once at
 * token-issuance time - see UHIS-1885.
 * </p>
 */
@Repository
public interface DistrictRepository extends JpaRepository<District, Long> {

    /**
     * Scalar projection deliberately avoids loading the full {@link District} entity.
     */
    @Query("select distinct d.code from District d where d.id in "
            + "(select v.districtId from Village v where v.id in :villageIds)")
    Set<String> findDistinctCodesByVillageIds(@Param("villageIds") Set<Long> villageIds);

    /**
     * Districts of the chiefdoms (upazilas) a chiefdom-scoped user (e.g. HE) is allocated to via
     * {@code user_chiefdom}; such users have no village or organization rows to resolve from.
     */
    @Query("select distinct d.code from District d where d.id in "
            + "(select c.districtId from Chiefdom c where c.id in "
            + "(select uc.chiefdomId from UserChiefdom uc "
            + "where uc.userId = :userId and uc.isDeleted = false and uc.isActive = true))")
    Set<String> findDistinctCodesByUserChiefdoms(@Param("userId") Long userId);
}
