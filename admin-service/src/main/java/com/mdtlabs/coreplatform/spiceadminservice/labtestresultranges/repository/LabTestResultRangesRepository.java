package com.mdtlabs.coreplatform.spiceadminservice.labtestresultranges.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.model.entity.spice.LabTestResultRange;

/**
 * <p>
 * This repository class maintains the custom functions needs for
 * Lab Test Result Range module.
 * </p>
 *
 * @author Jeyaharini T A created on Feb 7, 2023
 *
 */
@Repository
public interface LabTestResultRangesRepository extends JpaRepository<LabTestResultRange, Long> {

    public static final String GET_LAB_TEST_RESULT_RANGES = " FROM LabTestResultRange"
            + " WHERE Id IN (:ids) AND isDeleted = :isDeleted";

    /**
     * <p>
     * Get lab test result range by id and is deleted.
     * </p>
     *
     * @param id - id
     * @param isDeleted - true or false
     * @return LabTestResultRange - entity
     */
    public LabTestResultRange findByIdAndIsDeleted(long id, boolean isDeleted);

    /**
     * <p>
     * To get the list of lab test result ranges based on the id's.
     * </p>
     *
     * @param ids       - list of ids
     * @param isDeleted - true or false
     * @return List of LabTestResultRange
     */
    @Query(value = GET_LAB_TEST_RESULT_RANGES)
    public List<LabTestResultRange> findByIdsAndIsDeleted(@Param("ids") List<Long> ids,
            @Param("isDeleted") boolean isDeleted);

    /**
     * <p>
     * To get the list of lab test result range based on the lab test result id.
     * </p>
     *
     * @param labTestResultId - lab test result id
     * @param isDeleted       - true or false
     * @return list of lab test result range
     */
    public List<LabTestResultRange> findByLabTestResultIdAndIsDeletedOrderByDisplayOrderAsc(
            long labTestResultId, boolean isDeleted);

    /**
     * <p>
     * To get the list of lab test result range based on the lab test result ids.
     * </p>
     *
     * @param labTestResultIds - lab test result ids
     * @param isDeleted       - true or false
     * @return list of lab test result range
     */
    public List<LabTestResultRange> findByLabTestResultIdInAndIsDeletedOrderByDisplayOrderAsc(List<Long> labTestResultIds, boolean isDeleted);

}
