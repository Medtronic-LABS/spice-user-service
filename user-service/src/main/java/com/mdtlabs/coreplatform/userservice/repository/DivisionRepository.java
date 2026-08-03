package com.mdtlabs.coreplatform.userservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.Division;

/**
 * Read-only repository for Division (resolve division name for user-division DTOs).
 */
@Repository
public interface DivisionRepository extends JpaRepository<Division, Long> {
}
