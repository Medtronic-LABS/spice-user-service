package com.mdtlabs.coreplatform.userservice.repository;

import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.entity.Organization;

/**
 * <p>
 * This is the repository class for communicate link between server side and
 * database. This class used to perform all the organization module action in
 * database. In query annotation (nativeQuery = true) the below query perform
 * like SQL. Otherwise its perform like HQL default value for nativeQuery FALSE
 * </p>
 *
 * @author VigneshKumar created on Jan 30, 2022
 */
@Repository
public interface OrganizationRepository
	extends JpaRepository<Organization, Long>, PagingAndSortingRepository<Organization, Long> {

    public static final String GET_ORGANIZATION = "select organization from Organization  as organization ";

    public static final String GET_ALL_ORGANIZATIONS = GET_ORGANIZATION + "where organization.isActive =:status ";

    public static final String GET_ORGANIZATIONS_BY_IDS = GET_ORGANIZATION
            + "where organization.id in (:organizationIds)";

    public static final String GET_ORGANIZATION_BY_ID = GET_ORGANIZATION + "where organization.id =:id ";

    public static final String GET_ORGANIZATION_BY_NAME = GET_ORGANIZATION + "where organization.name =:name ";

    public static final String GET_CHILD_ORG_COUNT = "select count(o2) as siteCount,(select count(id) "
            + "from organization o where o.parent_organization_id = :tenantId) as OUCount from "
            + "organization o2 where o2.parent_organization_id in (select id from organization"
            + " o where o.parent_organization_id = :tenantId)";
	
	/**
	 * <p>
	 * This method used to get the organization detail using id.
	 * </p>
	 *
	 * @param id - organization id
	 * @return Organization Entity
	 */
	@Query(value = GET_ORGANIZATION_BY_ID)
	public Organization getOrganizationById(@Param(Constants.ID) long id);

	/**
	 * <p>
	 * Gets organization using name and isDeleted fields.
	 * </p>
	 *
	 * @param name - organization name
	 * @return Organization - organization entity
	 */
	public Organization findByNameIgnoreCaseAndIsDeletedFalse(String name);

	/**
	 * <p>
	 * Finds organization by its parent organization Id.
	 * </p>
	 *
	 * @param parentOrganizationId - parentOrganization Id
	 * @return List(Organization) - List of organization entities.
	 */
	List<Organization> findByParentOrganizationId(long parentOrganizationId);

	/**
	 * <p>
	 * Finds organizations by parent organization id list.
	 * </p>
	 *
	 * @param childOrgIds child organization Id list
	 * @return List(Organization) list of Organization entity.
	 */
	List<Organization> findByParentOrganizationIdIn(List<Long> childOrgIds);

	/**
	 * <p>
	 * To get Organization based on id and isDeleted fields.
	 * </p>
	 *
	 * @param id organization id
	 * @return Organization entity
	 */
	Organization findByIdAndIsDeletedFalse(Long id);
	
	/**
	 * <p>
	 * Gets list of organization based on isActive field and list of Id.
	 * </p>
	 * 
	 * @param isActive - isActive
	 * @param idList - List of organization Ids.  
	 * @return Set(Organization) - Set of Organization Entities.
	 */
	public Set<Organization> findByIsDeletedFalseAndIsActiveAndIdIn(boolean isActive, List<Long> idList);
	
	/**
	 * <p>
	 * To get organization by form data id.
	 * </p>
	 *
	 * @param formDataId
	 * @param country
	 * @param booleanFalse
	 * @return Organization entity.
	 */
    public Organization findByFormDataIdAndFormNameAndIsDeleted(long formDataId, String country, Boolean booleanFalse);

	/**
	 * <p>
	 * Get the organizations based on the id.
	 * </p>
	 *
	 * @param organizationIds Organization's ids.
	 * @return List of {@link Organization} entity.
	 * @author Vishwaeaswaran M.
	 */
	List<Organization> findByIsDeletedFalseAndIdIn(List<Long> organizationIds);
}
