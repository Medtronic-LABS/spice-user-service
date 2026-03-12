package com.mdtlabs.coreplatform.userservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.Branch;

/**
 * Read-only repository for Branch (Phase 3: resolve branch name/code for user-branch DTOs).
 */
@Repository
public interface BranchRepository extends JpaRepository<Branch, Long> {
}
