package com.mdtlabs.coreplatform.userservice.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.UserDivision;

/**
 * Repository for user–division assignment.
 */
@Repository
public interface UserDivisionRepository extends JpaRepository<UserDivision, Long> {

    List<UserDivision> findByUserId(Long userId);

    List<UserDivision> findByUserIdAndIsDeletedFalseAndIsActiveTrue(Long userId);

    @Query("SELECT ud.divisionId FROM UserDivision ud WHERE ud.userId = :userId "
            + "AND ud.isDeleted = false AND ud.isActive = true")
    List<Long> findDivisionIdsByUserId(@Param(Constants.USER_ID_PARAM) Long userId);

    List<UserDivision> findByUserIdInAndIsDeletedFalseAndIsActiveTrue(List<Long> userIds);

    @Modifying
    @Query("UPDATE UserDivision ud SET ud.isDeleted = true WHERE ud.userId = :userId")
    void softDeleteByUserId(@Param("userId") Long userId);
}
