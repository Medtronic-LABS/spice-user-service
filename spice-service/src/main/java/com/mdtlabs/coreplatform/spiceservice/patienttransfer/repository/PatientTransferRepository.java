package com.mdtlabs.coreplatform.spiceservice.patienttransfer.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTransfer;
import com.mdtlabs.coreplatform.common.model.enumeration.spice.PatientTransferStatus;

@Repository
public interface PatientTransferRepository extends JpaRepository<PatientTransfer, Long> {
    
    public static final String GET_PATIENT_TRANSFER = "select patientTransfer from PatientTransfer as patientTransfer ";

    public static final String GET_PATIENT_TARNSFER_COUNT = "select count(patientTransfer.id) from PatientTransfer as patientTransfer "
        + "where patientTransfer.isDeleted = false and patientTransfer.isShow = true and ((patientTransfer.oldSite.id = :siteId and patientTransfer.transferBy.id = :userId ) or (patientTransfer.transferTo.id = :userId and patientTransfer.transferStatus = 'PENDING' and patientTransfer.transferSite.id = :siteId))";

    public static final String GET_PATIENT_TARNSFER_BY_PATIENT_TRACKER_AND_STATUS = GET_PATIENT_TRANSFER
            + "where patientTransfer.isDeleted = false and patientTransfer.transferStatus = :transferStatus and patientTransfer.patientTracker.id = :patientTrackerId";

    public static final String GET_PATIENT_TARNSFER_BY_PATIENT_TRACKER = GET_PATIENT_TRANSFER
            + "where patientTransfer.patientTracker.id = :patientTrackerId";

    public static final String GET_INCOMING_LIST = GET_PATIENT_TRANSFER
            + "where patientTransfer.isDeleted = false and patientTransfer.transferSite.id = :siteId and patientTransfer.transferTo.id = :transferTo and patientTransfer.transferStatus = :transferStatus order by patientTransfer.updatedAt desc";

    public static final String GET_OUTGOING_LIST = GET_PATIENT_TRANSFER
            + "where patientTransfer.isDeleted = false and patientTransfer.oldSite.id = :siteId and patientTransfer.transferBy.id = :transferBy and patientTransfer.isShow = true order by patientTransfer.updatedAt desc";

    public PatientTransfer findByIdAndIsDeleted(long id, boolean isDeleted);

    /**
     * <p>
     * Get PatientTransfer by patientTracker.
     * </p>
     *
     * @param patientTrackId patient tracker id
     * @return PatientTransfer entity
     */
    @Query(value = GET_PATIENT_TARNSFER_BY_PATIENT_TRACKER_AND_STATUS)
    public PatientTransfer findByPatientTrackIdAndTransferStatus(@Param("patientTrackerId") Long patientTrackerId,
        @Param("transferStatus") PatientTransferStatus transferStatus);

    /**
     * <p>
     * Get PatientTransfer count.
     * </p>
     *
     * @param patientTrackId patient tracker id
     * @return PatientTransfer count
     */
    @Query(value = GET_PATIENT_TARNSFER_COUNT)
    public Long getPatientTransferCount(@Param("siteId") Long siteId,
        @Param("userId") Long userId);

    /**
     * <p>
     * Get list of incoming patient list.
     * </p>
     *
     * @param siteId site id
     * @param transferTo
     * @return PatientTransfer list
     */
    @Query(value = GET_INCOMING_LIST)
    public List<PatientTransfer> getIncomingList(@Param("siteId") Long siteId,
        @Param("transferTo") Long transferTo, @Param("transferStatus") PatientTransferStatus transferStatus);

    /**
     * <p>
     * Get list of incoming patient list..
     * </p>
     *
     * @param siteId site id
     * @param transferBy
     * @return PatientTransfer list
     */
    @Query(value = GET_OUTGOING_LIST)
    public List<PatientTransfer> getOutgoingList(@Param("siteId") Long siteId,
        @Param("transferBy") Long transferBy);
    
    /**
     * <p>
     * Get list of PatientTransfer by patientTracker.
     * </p>
     *
     * @param patientTrackId - patient track id
     * @return PatientTransfer entity
     */
    @Query(value = GET_PATIENT_TARNSFER_BY_PATIENT_TRACKER)
    public List<PatientTransfer> findByPatientTrackId(@Param("patientTrackerId") Long patientTrackerId);
}