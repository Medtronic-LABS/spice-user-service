package com.mdtlabs.coreplatform.userservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.District;

/**
 * Read-only repository for District (Phase 3: resolve district name for user-district DTOs).
 */
@Repository
public interface DistrictRepository extends JpaRepository<District, Long> {
}
