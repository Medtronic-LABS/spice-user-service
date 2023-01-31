package com.mdtlabs.coreplatform.spiceservice.customizedmodules.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.mdtlabs.coreplatform.common.model.entity.spice.BpLog;
import com.mdtlabs.coreplatform.common.model.entity.spice.CustomizedModule;

/**
 * <p>
 * This interface is used for maintaining connection between server and database
 * for CustomizedModules Entity.
 * </p>
 *
 * @since Jun 30, 2022
 * @author Niraimathi S
 */
public interface CustomizedModuleRepository extends JpaRepository<CustomizedModule, Long> {
 
  /**
   * <p>
   * Get list of CustomizedModule by patientTracker.
   * </p>
   *
   * @param patientTrackId - patient track id
   * @return CustomizedModule entity
   */
  public List<CustomizedModule> findBypatientTrackId(long patientTrackId);
}
