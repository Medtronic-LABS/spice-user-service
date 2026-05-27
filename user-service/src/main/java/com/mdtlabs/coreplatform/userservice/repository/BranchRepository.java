package com.mdtlabs.coreplatform.userservice.repository;

import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.Branch;

/**
 * Read-only repository for Branch (Phase 3: resolve branch name/code for user-branch DTOs).
 */
@Repository
public interface BranchRepository extends JpaRepository<Branch, Long>, JpaSpecificationExecutor<Branch> {

    /**
     * Finds all active, non-deleted branches by IDs, ordered by name.
     *
     * @param ids set of branch IDs
     * @return list of branches
     */
    List<Branch> findByIdInAndIsDeletedFalseOrderByNameAsc(Set<Long> ids);
}
