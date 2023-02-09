package com.mdtlabs.coreplatform.spiceservice.common.repository;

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


    public static final String UPDATE_REDRISK_STATUS = "update RedRiskNotification as redrisk"
    	+ " set redrisk.status = :updatedStatus where redrisk.isDeleted=false " 
    	+ "and redrisk.patientTrackId=:patientTrackId and redrisk.status=:status";
    
    /**
     * Update the red risk status of a patient.
     *
     * @param updatedStatus - status to be updated
     * @param patientTrackId - patient track id
     * @return int - integer value
     */
    @Transactional
	@Modifying
    @Query(value = UPDATE_REDRISK_STATUS)
    public int updateRedRiskStatus(@Param("updatedStatus") String updatedStatus, 
    	@Param("patientTrackId") long patientTrackId, @Param("status") String status);
    
}
