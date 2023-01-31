package com.mdtlabs.coreplatform.spiceservice.patientmedicalcompliance.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.model.entity.spice.PatientMedicalCompliance;

/**
 * <p>
 * This is the repository class for communicate link between server side and
 * database. This class used to perform all the patient medical compliance
 * module action in database.
 * In query annotation (nativeQuery = true) the below query perform like SQL.
 * Otherwise its perform like HQL default value for nativeQuery FALSE
 * </p>
 *
 * @author VigneshKumar created on Jun 20, 2022
 */
@Repository
public interface PatientMedicalComplianceRepository extends JpaRepository<PatientMedicalCompliance, Long> {

  /**
   * <p>
   * Get list of PatientMedicalCompliance by patientTracker.
   * </p>
   *
   * @param patientTrackId - patient track id
   * @return PatientMedicalCompliance entity
   */
  public List<PatientMedicalCompliance> findByPatientTrackIdAndIsDeleted(Long patientTrackId,
        	Boolean isDeleted);    

  /**
   * <p>
   * Get list of PatientMedicalCompliance by patientTracker.
   * </p>
   *
   * @param patientTrackId - patient track id
   * @return PatientMedicalCompliance entity
   */
  public List<PatientMedicalCompliance> findBypatientTrackId(long patientTrackId);

}
