package com.mdtlabs.coreplatform.spiceservice.patientlabtest.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.model.entity.spice.PatientLabTest;
import com.mdtlabs.coreplatform.common.model.entity.spice.PrescriptionHistory;

import java.util.List;

/**
 * <p>
 * This repository class is responsible for communication between database and
 * server side.
 * </p>
 *
 * @author Niraimathi S created on Jun 30, 2022
 */
@Repository
public interface PatientLabTestRepository extends JpaRepository<PatientLabTest, Long> {

    public static final String GET_PATIENT_LABTEST_LIST = "SELECT p from PatientLabTest as p where "
            + "p.patientTrackId = :patientTrackId AND (:patientVisitId is null or p.patientVisitId = :patientVisitId) "
            + "AND p.isDeleted=:isDeleted";

    public static final String GET_PATIENT_LABTEST_LIST_WITH_CONDITION = "SELECT p from PatientLabTest as p where "
            + "p.patientTrackId = :patientTrackId AND (:patientVisitId is null or p.patientVisitId = :patientVisitId) "
            + "AND p.isDeleted=:isDeleted AND p.resultUpdateBy is null";
            
    public static final String GET_PATIENT_LAB_TEST_COUNT = 
    "Select count(labtest.id) from PatientLabTest as labtest where labtest.isReviewed=false and labtest.isDeleted=false and labtest.resultUpdateBy is not null and labtest.patientTrackId=:patientTrackId"; 

    public static final String GET_PATIENT_LABTEST_WITHOUT_RESULTS = "SELECT labtests from PatientLabTest as labtests "
            + "where labtests.resultDate is null AND labtests.patientTrackId =:patientTrackId AND labtests.tenantId"
            + "=:tenantId AND labtests.isDeleted = false";
    
    /**
     * <p>
     * Gets patient lab test list based on patient track id and patient visit id.
     * </p>
     *
     * @param patientTrackId Patient Track Id
     * @param patientVisitId Patient visit id
     * @param isDeleted      - true or false
     * @return List of PatientLabTest Entities
     */
    @Query(value = GET_PATIENT_LABTEST_LIST)
    List<PatientLabTest> getPatientLabTestList(@Param("patientTrackId") Long patientTrackId,
                                               @Param("patientVisitId") Long patientVisitId,
                                               @Param("isDeleted") Boolean isDeleted);

    /**
     * <p>
     * Gets the patient lab test list based on patient track id, patient visit id and
     * referred by.
     * </p>
     *
     * @param patientTrackId Patient Track Id
     * @param patientVisitId Patient visit id
     * @param isDeleted      - true or false
     * @return List of PatientLabTest Entities
     */
    @Query(value = GET_PATIENT_LABTEST_LIST_WITH_CONDITION)
    List<PatientLabTest> getPatientLabTestListWithCondition(@Param("patientTrackId") Long patientTrackId,
                                                            @Param("patientVisitId") Long patientVisitId,
                                                            @Param("isDeleted") Boolean isDeleted);

    /**
     * <p>
     * Gets a patientLabTest based on id and is deleted values.
     * </p>
     *
     * @param id        patientLabtestId
     * @param isDeleted isDeleted
     * @return PatientLabTest entity.
     */
    PatientLabTest findByIdAndIsDeleted(Long id, Boolean isDeleted);

    /**
     * <p>
     * Gets list of patient lab test by patient visit id and is deleted.
     * </p>
     *
     * @param patientVisitId patient visit id.
     * @param isDeleted      isDeleted
     * @return List of PatientLabTest entities.
     */
    List<PatientLabTest> findAllByPatientVisitIdAndIsDeleted(Long patientVisitId, Boolean isDeleted);

    /**
     * <p>
     * Gets patient lab test which are without result dates.
     * </p>
     *
     * @param patientTrackId PatientTrackId
     * @param tenantId       TenantId
     * @return List of PatientLabTest entities.
     */
    @Query(GET_PATIENT_LABTEST_WITHOUT_RESULTS)
    List<PatientLabTest> getPatientLabTestsWithoutResults(@Param("patientTrackId") long patientTrackId,
                                                          @Param("tenantId") Long tenantId);

	/**
	 * <p>
     * Gets no reviewed patient lab tests count.
     * </p>
     *
     * @param patientTrackId PatientTrackId
     * @return count of PatientLabTest entities.
     */
    @Query(value = GET_PATIENT_LAB_TEST_COUNT)
    public int getLabTestNoReviewedCount(@Param("patientTrackId") Long patientTrackId);

    /**
     * <p>
     * Gets patient lab test by id and tenantId
     * </p>
     *
     * @param id id
     * @param tenantId TenantId
     * @return PatientLabTest entity.
     */
    public PatientLabTest findByIdAndTenantId(Long id, Long tenantId);
    
    /**
     * <p>
     * Get list of PatientLabTest by patientTracker and isDeleted.
     * </p>
     *
     * @param patientTrackId - patient track id
     * @param isDeleted - true or false
     * @return PatientLabTest entity
     */
    public List<PatientLabTest> findByPatientTrackIdAndIsDeleted(long patientTrackId, boolean isDeleted);

    /**
     * <p>
     * Get list of PatientLabTest by patientTracker.
     * </p>
     *
     * @param patientTrackId - patient track id
     * @return PatientLabTest entity
     */
    public List<PatientLabTest> findBypatientTrackId(long patientTrackId);
}
