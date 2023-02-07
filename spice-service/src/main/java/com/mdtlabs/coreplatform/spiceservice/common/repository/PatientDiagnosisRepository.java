package com.mdtlabs.coreplatform.spiceservice.common.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.model.entity.spice.PatientDiagnosis;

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
public interface PatientDiagnosisRepository extends JpaRepository<PatientDiagnosis, Long> {

    /**
     * This methods finds a patientDiagnosis by patientTrackId, isActive and
     * isDeleted Fields.
     *
     * @param patientTrackId - patient track id
     * @param isActive       - true or false
     * @param isDeleted      - true or false
     * @return PatientDiagnosis Entity.
     */
    PatientDiagnosis findByPatientTrackIdAndIsActiveAndIsDeleted(Long patientTrackId, Boolean isActive,
            Boolean isDeleted);

}
