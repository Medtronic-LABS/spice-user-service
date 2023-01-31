package com.mdtlabs.coreplatform.spiceservice.common.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.mdtlabs.coreplatform.common.model.entity.spice.RedRiskNotification;

/**
 * This is the repository which acts as link between server side and database. 
 * This class is used to perform all the complaints module action in database.
 * In query annotation (nativeQuery = true), the below query perform like SQL. 
 * Otherwise it performs like HQL.
 *
 *@since Jun 30, 2022
 *@author Karthick Murugesan
 */
@Repository
public interface RedRiskNotificationRepository extends JpaRepository<RedRiskNotification, Long> {
    
  /**
   * <p>
   * Get list of RedRiskNotification by patientTracker.
   * </p>
   *
   * @param patientTrackId - patient track id
   * @return RedRiskNotification entity
   */  
    public List<RedRiskNotification> findByPatientTrackId(long patientTrackId);   
}
