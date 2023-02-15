package com.mdtlabs.coreplatform.spiceservice.patientsymptom.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.mdtlabs.coreplatform.common.model.entity.spice.PatientComorbidity;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientSymptom;

import java.util.List;

/**
 * <p>
 * This is the repository class for communicate link between server side and
 * database. This class used to perform all the user module action in database.
 * In query annotation (nativeQuery = true) the below query perform like SQL.
 * Otherwise its perform like HQL default value for nativeQuery FALSE
 * </p>
 *
 * @author VigneshKumar created on Jun 20, 2022
 */
@Repository
public interface PatientSymptomRepository extends JpaRepository<PatientSymptom, Long> {

    /**
     * <p>
     * Get list of patient symptoms by patient tracker id.
     * </p>
     * 
     * @param patientTrackerId  - patient tracker id
     * @return List of Symptom entity
     */
    public List<PatientSymptom> findByPatientTrackerIdOrderByUpdatedAtDesc(long patientTrackerId);
    
    /**
     * <p>
     * Get list of PatientSymptom by patientTracker.
     * </p>
     *
     * @param patientTrackId patient tracker id
     * @return PatientSymptom entity
     */    
    public List<PatientSymptom> findByPatientTrackerIdAndIsDeleted(Long patientTrackId,
        	Boolean isDeleted);

    /**
     * <p>
     * Get list of PatientSymptom by patientTracker.
     * </p>
     *
     * @param patientTrackId patient tracker id
     * @return PatientSymptom entity
     */
    public List<PatientSymptom> findBypatientTrackerId(long patientTrackerId);
}
