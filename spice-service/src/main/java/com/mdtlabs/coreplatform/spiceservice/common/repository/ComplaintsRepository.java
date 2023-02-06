package com.mdtlabs.coreplatform.spiceservice.common.repository;

import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.model.entity.spice.Complaints;
import com.mdtlabs.coreplatform.common.repository.GenericRepository;

/**
 * <p>
 * This is the repository which acts as link between server side and database. 
 * This class is used to perform all the complaints module action in database.
 * In query annotation (nativeQuery = true), the below query perform like SQL. 
 * Otherwise it performs like HQL.
 * </p>
 *
 * @since Jun 30, 2022
 * @author Karthick Murugesan
 */
@Repository
public interface ComplaintsRepository extends GenericRepository<Complaints> {
	
	public static final String GET_COMPLAINTS_BY_IDS = "select complaints from Complaints as complaints"
		+ " where complaints.id in (:complaintIds)";

	/**
	 * <p>
	 * This method used to get the Complaints using set of ids.
	 * </p>
	 *
	 * @param complaintIds - set of complaint id
	 * @return Set of Complaints Entity
	 */
	@Query(value = GET_COMPLAINTS_BY_IDS)
	public Set<Complaints> getComplaintsByIds(@Param("complaintIds") Set<Long> complaintIds);

	/**
	 * This method used to find list of complaints by id.
	 *
	 * @return List of Complaints
	 */
	List<Complaints> findByIsDeletedFalseAndIsActiveTrue();
}
