package com.mdtlabs.coreplatform.userservice.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.UserDistrict;

/**
 * Repository for user–district assignment – Divisional Manager (Phase 3: Branch/AM/DM).
 */
@Repository
public interface UserDistrictRepository extends JpaRepository<UserDistrict, Long> {

    List<UserDistrict> findByUserId(Long userId);
    List<UserDistrict> findByUserIdAndIsDeletedFalseAndIsActiveTrue(Long userId);
    List<UserDistrict> findByUserIdInAndIsDeletedFalseAndIsActiveTrue(List<Long> userIds);

    @Modifying
    @Query("UPDATE UserDistrict ud SET ud.isDeleted = true WHERE ud.userId = :userId")
    void softDeleteByUserId(@Param("userId") Long userId);
}
