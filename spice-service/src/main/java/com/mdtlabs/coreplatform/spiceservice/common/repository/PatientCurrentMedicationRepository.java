package com.mdtlabs.coreplatform.spiceservice.common.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.model.entity.spice.PatientCurrentMedication;

/**
 * <p>
 * This is the repository class for communicate link between server side and
 * database. This class used to perform all the PatientCurrentMedication module
 * action in database. In query annotation (nativeQuery = true) the below query
 * perform like SQL. Otherwise its perform like HQL default value for
 * nativeQuery FALSE
 * </p>
 *
 * @author Karthick Murugesan created on Feb 06, 2023
 */
@Repository
public interface PatientCurrentMedicationRepository extends JpaRepository<PatientCurrentMedication, Long> {

    /**
     * <p>
     * Get list of PatientCurrentMedication by patientTracker and isDeleted.
     * </p>
     * 
     * @param patientTrackId - patient track id
     * @return PatientCurrentMedication entity
     */
    public List<PatientCurrentMedication> findByPatientTrackIdAndIsDeleted(Long patientTrackId,
                Boolean isDeleted);
        
    /**
     * <p>
     * Get list of PatientCurrentMedication by patientTracker.
     * </p>
     *
     * @param patientTrackId - patient track id
     * @return PatientCurrentMedication entity
     */
    public List<PatientCurrentMedication> findBypatientTrackId(long patientTrackId);
}
