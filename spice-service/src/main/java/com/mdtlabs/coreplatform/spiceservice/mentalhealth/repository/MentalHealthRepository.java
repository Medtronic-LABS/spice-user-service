package com.mdtlabs.coreplatform.spiceservice.mentalhealth.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.mdtlabs.coreplatform.common.model.entity.spice.MentalHealth;

import java.util.List;


/**
 * <p>
 * This repository class is responsible for communication between database and
 * server side.
 * </p>
 *
 * @author Karthick Murugesan created on Feb 07, 2023
 */
@Repository
public interface MentalHealthRepository extends JpaRepository<MentalHealth, Long> {

    public static final String UPDATE_LATEST_STATUS = "Update MentalHealth as mentalhealth "
    	+ "set mentalhealth.isLatest=false "
    	+ "where mentalhealth.patientTrackId=:patientTrackId and mentalhealth.isLatest=true"
    	+ " and mentalhealth.isDeleted=false"; 
    
    /**
     * <p>
     * This method is used to get mental health by patient track id.
     * </p>
     *
     * @param patientTrackId - patient track id
     * @param isDeleted      - true or false
     * @param isLatest       - true or false
     * @return Mental health - entity
     */
    public MentalHealth findByPatientTrackIdAndIsDeletedAndIsLatest(Long patientTrackId, Boolean isDeleted,
            Boolean isLatest);

    /**
     * <p>
     * This method is used to get mental health by id.
     * </p>
     *
     * @param id        - mental health id
     * @param isDeleted - true or false
     * @return MentalHealth - entity
     */
    public MentalHealth findByIdAndIsDeleted(Long id, Boolean isDeleted);

    /**
     * <p>
     * This method is used to update latest status.
     * </p>
     *
     * @param patientTrackId - patient track id
     * @return int - update status
     */
    @Modifying
    @Transactional
    @Query(value = UPDATE_LATEST_STATUS)
    public int updateLatestStatus(@Param("patientTrackId")long patientTrackId);
    
    /**
     * <p>
     * This method is used to get mental health by patient track id.
     * </p>
     *
     * @param patientTrackId - patient track id
     * @param isDeleted      - true or false
     * @return Mental health - entity
     */
    public List<MentalHealth> findByPatientTrackIdAndIsDeleted(Long patientTrackId,
        	Boolean isDeleted);
            
    /**
     * <p>
     * Get list of MentalHealth by patientTracker.
     * </p>
     *
     * @param patientTrackId - patient track id
     * @return MentalHealth entity
     */
    public List<MentalHealth> findBypatientTrackId(long patientTrackId);
}
