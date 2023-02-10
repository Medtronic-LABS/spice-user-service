package com.mdtlabs.coreplatform.spiceservice.patientsymptom.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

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
}
