package com.mdtlabs.coreplatform.spiceservice.prescription.repository;

import java.util.Date;
import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.model.entity.spice.Prescription;

/**
 * This repository will maintains the custom functions for Prescription.
 *
 * @author Jeyaharini T A
 *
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
	 * To get the prescriptions by its id's.
	 *
	 * @param ids - set of ids
	 * @return List of Prescription
	 */
	@Query(value = GET_PRESCRIPTIONS)
	public List<Prescription> getPrescriptions(@Param("ids") Set<Long> ids);

	/**
	 * getRefillPrescriptions To get the prescriptions by patient track id and
	 * deleted status.
	 *
	 * @param patientTrackId - patient track id
	 * @param isDeleted - true or false
	 * @return List - list of prescription entity
	 */
	public List<Prescription> findByPatientTrackIdAndIsDeleted(long patientTrackId, boolean isDeleted);

	/**
	 * To get the prescriptions by patient track id and deleted status.
	 *
	 * @param patientTrackId - patient track id
	 * @param isDeleted - true or false
	 * @return List - list of prescription entity
	 */
	public List<Prescription> findByPatientTrackIdAndPatientVisitIdAndIsDeleted(Long patientTrackId,
		Long patientVisitId, boolean isDeleted);

	/**
	 * To get prescription count.
	 *
	 * @param endDate - end date
	 * @param patientTrackId - patient track id
	 * @return int - prescription count
	 */
	@Query(value = PRESCRIPTION_COUNT)
	public int getPrecriptionCount(@Param("endDate") Date endDate, @Param("patientTrackId") Long patientTrackId);

	/**
	 * This method is used to get refill prescriptions.
	 *
	 * @param patientTrackId - patient track id
	 * @param remainingPrescriptionDays - remaining prescription days
	 * @param isDeleted - true or false
	 * @return List - list of prescription
	 */
	@Query(value = GET_REFILL_PRESCRIPTIONS)
	public List<Prescription> getRefillPrescriptions(@Param("patientTrackId") Long patientTrackId,
		@Param("remainingPrescriptionDays") int remainingPrescriptionDays,
		@Param("isDeleted") boolean isDeleted);

	/**
	 * To get active prescriptions.
	 *
	 * @param ids - list of ids
	 * @param isDeleted - true or false
	 * @return List of Prescription
	 */
	@Query(value = GET_ACTIVE_PRESCRIPTIONS)
	List<Prescription> getActivePrescriptions(@Param("ids") List<Long> ids, @Param("isDeleted") Boolean isDeleted);

	/**
	 * This method is used to get list of prescription by patient track id. 
	 *
	 * @param patientTrackId - patient track id
	 * @param remainingPrescriptionDays - remaining prescription days
	 * @return List - prescription list
	 */
	public List<Prescription> findByPatientTrackIdAndRemainingPrescriptionDaysGreaterThan(
		long patientTrackId, int remainingPrescriptionDays);

	/**
	 * This method is used to get prescription by patient track id.
	 *
	 * @param patientTrackId - patient track id
	 * @param tenantId - tenant id
	 * @return Prescription - entity
	 */
	public Prescription findFirstByPatientTrackIdAndTenantIdOrderByUpdatedByDesc(
		long patientTrackId, Long tenantId);

}
