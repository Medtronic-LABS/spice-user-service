package com.mdtlabs.coreplatform.spiceservice.screeninglog.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.mdtlabs.coreplatform.common.model.entity.spice.ScreeningLog;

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
public interface ScreeningLogRepository extends JpaRepository<ScreeningLog, Long> {
    public static final String UPDATE_LATEST_STATUS = "update ScreeningLog as screeninglog "
    	+ "set screeninglog.isLatest=:isLatest where screeninglog.id=:id";

    /**
     * This method is used to get screening log by id.
     *
     * @param id - screenlog id
     * @param isDeleted - true or false
     * @param isLatest - true or false
     * @return ScreeningLog - entity
     */
    public ScreeningLog findByIdAndIsDeletedAndIsLatest(long id, boolean isDeleted, boolean isLatest);


    /**
     * This method is used to update latest status.
     *
     * @param id - screenlog id
     * @param isLatest - true or false
     * @return int - update status
     */
    @Transactional
    @Modifying
    @Query(value = UPDATE_LATEST_STATUS)
    public int updateLatestStatus(@Param("id") long id, @Param("isLatest") boolean isLatest);

    /**
     * This method is used to get screening log by id.
     *
     * @param id - screening log id
     * @return ScreeningLog - entity
     */
    ScreeningLog findByIdAndIsDeletedFalseAndIsLatestTrue(long id);
}
