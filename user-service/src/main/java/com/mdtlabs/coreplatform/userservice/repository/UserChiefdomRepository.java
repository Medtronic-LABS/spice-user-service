package com.mdtlabs.coreplatform.userservice.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.UserChiefdom;

/**
 * Repository for user–chiefdom (upazila) assignment – Area Manager (Phase 3: Branch/AM/DM).
 */
@Repository
public interface UserChiefdomRepository extends JpaRepository<UserChiefdom, Long> {

    List<UserChiefdom> findByUserId(Long userId);
    List<UserChiefdom> findByUserIdAndIsDeletedFalseAndIsActiveTrue(Long userId);
    List<UserChiefdom> findByUserIdInAndIsDeletedFalseAndIsActiveTrue(List<Long> userIds);

    @Modifying
    @Query("UPDATE UserChiefdom uc SET uc.isDeleted = true WHERE uc.userId = :userId")
    void softDeleteByUserId(@Param("userId") Long userId);
}
