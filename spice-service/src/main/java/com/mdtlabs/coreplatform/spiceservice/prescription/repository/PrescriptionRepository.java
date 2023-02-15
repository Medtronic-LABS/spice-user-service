package com.mdtlabs.coreplatform.spiceservice.prescription.repository;

import java.util.Date;
import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.entity.spice.Prescription;

/**
 * <p>
 * This repository will maintains the custom functions for Prescription.
 * </p>
 *
 * @author Jeyaharini T A created on Fen 10, 2023
 */
@Repository
public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {

	public static final String GET_PRESCRIPTIONS = "FROM Prescription WHERE id IN (:ids)";

	public static final String GET_ACTIVE_PRESCRIPTIONS = "FROM Prescription WHERE id IN (:ids) "
		+ "AND isDeleted = :isDeleted";

	public static final String GET_REFILL_PRESCRIPTIONS = "FROM Prescription pres WHERE "
		+ "pres.patientTrackId = :patientTrackId AND pres.remainingPrescriptionDays >"
		+ " :remainingPrescriptionDays AND isDeleted = :isDeleted";

	public static final String PRESCRIPTION_COUNT = "Select count(id) from Prescription"
		+ " as prescription where prescription.isDeleted=false and prescription.endDate"
		+ " <= :endDate and prescription.patientTrackId = :patientTrackId ";
	
	/**
	 * <p>
	 * To get the prescriptions by its id's.
	 * </p>
	 *
	 * @param ids - set of id's
	 * @return List of Prescription
	 */
	@Query(value = GET_PRESCRIPTIONS)
	public List<Prescription> getPrescriptions(@Param(Constants.IDS) Set<Long> ids);

	/**
	 * <p>
	 * To get the prescriptions by patient track id and
	 * deleted status.
	 * </p>
	 *
	 * @param patientTrackId - patient track id
	 * @param isDeleted - true or false
	 * @return List - list of prescription entity
	 */
	public List<Prescription> findByPatientTrackIdAndIsDeleted(long patientTrackId, boolean isDeleted);

	/**
	 * <p>
	 * To get the prescriptions by patient track id, visit id and deleted status.
	 * </p>
	 *
	 * @param patientTrackId
	 * @param patientVisitId
	 * @param isDeleted
	 * @return List - list of prescription entity
	 */
	public List<Prescription> findByPatientTrackIdAndPatientVisitIdAndIsDeleted(Long patientTrackId,
		Long patientVisitId, boolean isDeleted);

	/**
	 * <p>
	 * To get the prescription count.
	 * </p>
	 *
	 * @param endDate - end date
	 * @param patientTrackId - patient track id
	 * @return int - prescription count
	 */
	@Query(value = PRESCRIPTION_COUNT)
	public int getPrecriptionCount(@Param(Constants.END_DATE) Date endDate, @Param(Constants.PATIENT_TRACK_ID) Long patientTrackId);

	/**
	 * <p>
	 * This method is used to get refill prescriptions.
	 * </p>
	 *
	 * @param patientTrackId - patient track id
	 * @param remainingPrescriptionDays - remaining prescription days
	 * @param isDeleted - true or false
	 * @return List - list of prescription
	 */
	@Query(value = GET_REFILL_PRESCRIPTIONS)
	public List<Prescription> getRefillPrescriptions(@Param(Constants.PATIENT_TRACK_ID) Long patientTrackId,
		@Param(Constants.REMAINING_PRESCRIPTION_DAYS) int remainingPrescriptionDays,
		@Param(Constants.IS_DELETED) boolean isDeleted);

	/**
	 * <p>
	 * To get active prescriptions.
	 * </p>
	 *
	 * @param ids - list of id's
	 * @param isDeleted - true or false
	 * @return List of Prescription
	 */
	@Query(value = GET_ACTIVE_PRESCRIPTIONS)
	List<Prescription> getActivePrescriptions(@Param(Constants.IDS) List<Long> ids, @Param(Constants.IS_DELETED) Boolean isDeleted);

	/**
	 * <p>
	 * This method is used to get list of prescription by patient track id. 
	 * </p>
	 *
	 * @param patientTrackId - patient track id
	 * @param remainingPrescriptionDays - remaining prescription days
	 * @return List - prescription list
	 */
	public List<Prescription> findByPatientTrackIdAndRemainingPrescriptionDaysGreaterThan(
		long patientTrackId, int remainingPrescriptionDays);

	/**
	 * <p>
	 * This method is used to get the latest prescription by patient track id.
	 * </p>
	 *
	 * @param patientTrackId - patient track id
	 * @param tenantId - tenant id
	 * @return Prescription - entity
	 */
	public Prescription findFirstByPatientTrackIdAndTenantIdOrderByUpdatedByDesc(
		long patientTrackId, Long tenantId);
	
    /**
	 * <p>
     * Get list of Prescription by patientTracker.
	 * </p>
     *
     * @param patientTrackId - patient track id
     * @return Prescription entity
     */
    public List<Prescription> findBypatientTrackId(long patientTrackId);
}
