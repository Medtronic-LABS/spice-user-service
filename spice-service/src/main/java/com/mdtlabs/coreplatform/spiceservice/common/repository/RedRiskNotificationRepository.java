package com.mdtlabs.coreplatform.spiceservice.common.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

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
     * @param patientTrackId - patient track Id
     * @return List - RedRiskNotification entity list
     */
    public List<RedRiskNotification> findByPatientTrackId(long patientTrackId);

    /**
     * <p>
     * Gets Red risk notification by patient Track Id and status.
     * </p>
     *
     * @param patientTrackId - PatientTrack Id
     * @param status - status
     * @return RedRiskNotification - RedRiskNotification entity
     */
    public List<RedRiskNotification> findByPatientTrackIdAndIsDeletedFalseAndStatusIgnoreCase(Long patientTrackId,
        String status);
}
