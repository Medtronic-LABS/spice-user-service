package com.mdtlabs.coreplatform.userservice.repository;

import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.UserBranch;

/**
 * Repository for user–branch assignment (Phase 3: Branch/AM/DM).
 */
@Repository
public interface UserBranchRepository extends JpaRepository<UserBranch, Long> {

    List<UserBranch> findByUserId(Long userId);
    List<UserBranch> findByUserIdAndIsDeletedFalseAndIsActiveTrue(Long userId);

    List<UserBranch> findByUserIdInAndIsDeletedFalseAndIsActiveTrue(Set<Long> userIds);

    @Modifying
    @Query("UPDATE UserBranch ub SET ub.isDeleted = true WHERE ub.userId = :userId")
    void softDeleteByUserId(@Param("userId") Long userId);
}
