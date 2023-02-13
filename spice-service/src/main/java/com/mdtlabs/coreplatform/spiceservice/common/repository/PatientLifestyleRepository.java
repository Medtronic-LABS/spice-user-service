package com.mdtlabs.coreplatform.spiceservice.common.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.mdtlabs.coreplatform.common.model.entity.spice.PatientLifestyle;

/**
 * <p>
 * This is the repository which acts as link between server side and database. 
 * This class is used to perform all the complaints module action in database.
 * In query annotation (nativeQuery = true), the below query perform like SQL. 
 * Otherwise it performs like HQL.
 * </p>
 *
 * @author Karthick Murugesan created on Feb 06, 2023
 */
@Repository
public interface PatientLifestyleRepository extends JpaRepository<PatientLifestyle, Long> {
	
	/**
     * <p>
	 * Gets the PatientLifestyle entity by patient track id.
     * </p>
	 *
	 * @param id - patient track id
	 * @return PatientLifestyle entity
	 */
	public PatientLifestyle findFirstByPatientTrackIdOrderByUpdatedAtDesc(Long id);
	
    /**
     * <p>
     * Get list of PatientLifestyle by patientTracker.
     * </p>
     *
     * @param patientTrackId - patient track id
     * @return PatientLifestyle entity
     */
    public List<PatientLifestyle> findByPatientTrackId(long patientTrackId);
}
