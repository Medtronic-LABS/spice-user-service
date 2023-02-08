package com.mdtlabs.coreplatform.spiceservice.patienttreatmentplan.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTreatmentPlan;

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
public interface PatientTreatmentPlanRepository extends JpaRepository<PatientTreatmentPlan, Long> {

	/**
	 * <p>
	 * This method is used to get patient treatment by patient track id.
	 * </p>
	 *
	 * @param patientTrackId - patient track id
	 * @param isDeleted - true or false
	 * @return List - patient treatment plan
	 */
	public List<PatientTreatmentPlan> findByPatientTrackIdAndIsDeletedOrderByUpdatedAtDesc(
		long patientTrackId, boolean isDeleted);

	/**
	 * <p>
	 * This method is used to get patient treatment plan by patient track id and tenant id.
	 * </p>
	 *
	 * @param id - patient track id
	 * @param tenantId - tenant id
	 * @return PatientTreatmentPlan entity
	 */
	public PatientTreatmentPlan findByPatientTrackIdAndTenantId(Long id, Long tenantId);

	/**
	 * <p>
	 * This method is used to get patient treatment plan by id.
	 * </p>
	 *
	 * @param id - id
	 * @param isDeleted - true or false
	 * @return PatientTreatmentPlan entity
	 */
	public PatientTreatmentPlan findByIdAndIsDeleted(long id, boolean isDeleted);

	/**
	 * <p>
	 * Get patient treatment plan by patient track id and is deleted flag.
	 * </p>
	 *
	 * @param id - patient track id
	 * @param tenantId - tenant id
	 * @param booleanFalse - is deleted value
	 * @return PatientTreatmentPlan - entity
	 */
	public PatientTreatmentPlan findFirstByPatientTrackIdAndTenantIdAndIsDeletedOrderByUpdatedAtDesc(Long id, Long tenantId,
			Boolean booleanFalse);
}
