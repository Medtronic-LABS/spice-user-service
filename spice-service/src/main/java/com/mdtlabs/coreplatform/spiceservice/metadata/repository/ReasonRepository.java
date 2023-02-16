package com.mdtlabs.coreplatform.spiceservice.metadata.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.model.entity.spice.Reason;
import com.mdtlabs.coreplatform.common.repository.GenericRepository;

/**
 * This interface is responsible for performing database operations between
 * server and reason entity.
 *
 * @author Niraimathi S
 *
 */
@Repository
public interface ReasonRepository extends GenericRepository<Reason> {

    public static final String GET_REASON_BY_CULTURE = " select reason from Reason reason where reason.cultureId = :cultureId Order "
    + "by reason.displayOrder ASC";

    /**
     * <p>
	 * Gets list of Reason entities based on isDefault and isDeleted and culture id.
     * </p>
	 *
	 * @param cultureId
	 * @return List of Reason entities
	 */
    @Query(value = GET_REASON_BY_CULTURE)
    List<Reason> getReasonByCulture(long cultureId);

    /**
     * <p>
	 * Gets list of Reason entities based on isDefault and isDeleted.
     * </p>
	 *
	 * @return List of Reason entities
	 */
    public List<Reason> findByIsDeletedFalseAndIsActiveTrue();

}
