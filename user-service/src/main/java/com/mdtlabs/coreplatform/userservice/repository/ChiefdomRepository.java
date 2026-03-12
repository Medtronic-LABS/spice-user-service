package com.mdtlabs.coreplatform.userservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.Chiefdom;

/**
 * Read-only repository for Chiefdom (Phase 3: resolve chiefdom/upazila name for user-chiefdom DTOs).
 */
@Repository
public interface ChiefdomRepository extends JpaRepository<Chiefdom, Long> {
}
