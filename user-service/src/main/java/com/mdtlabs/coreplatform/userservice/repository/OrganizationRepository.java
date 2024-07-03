package com.mdtlabs.coreplatform.userservice.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.Organization;

/**
 * <p>
 * This is the repository class for communicate link between server side and
 * database. This class used to perform all the organization module action in
 * database. In query annotation (nativeQuery = true) the below query perform
 * like SQL. Otherwise its perform like HQL default value for nativeQuery FALSE.
 * </p>
 *
 * @author Karthick Murugesan created on Feb 01, 2024
 */
@Repository
public interface OrganizationRepository extends JpaRepository<Organization, Long> {

    /**
     * ids
     * <p>
     * This method is used to get Organization by its ID that has not been deleted.
     * </p>
     *
     * @param id {@link Long} The id of the organization need to retrieve from the
     *           database is given
     * @return {@link Organization} The organization for the given id which is not
     * deleted is retrieved
     */
    Organization findByIdAndIsDeletedFalse(Long id);

    /**
     * This method is used to find a list of organizations that have the given parent organization ID and are not deleted.
     *
     * @param id The ID of the parent organization.
     * @return List<Organization> A list of organizations that have the given parent organization ID and are not deleted.
     */
    List<Organization> findByParentOrganizationIdAndIsDeletedFalse(Long id);

    /**
     * This method is used to find an organization by its name, form name, deletion status, and active status.
     *
     * @param name      The name of the organization.
     * @param formName  The form name of the organization.
     * @param isDeleted The deletion status of the organization.
     * @param isActive  The active status of the organization.
     * @return Organization The organization that matches the given parameters.
     */
    Organization findByNameAndFormNameAndIsDeletedAndIsActive(String name, String formName, boolean isDeleted, boolean isActive);

    /**
     * This method is used to find a list of organizations by their IDs, which are not deleted and are active.
     *
     * @param ids The IDs of the organizations.
     * @return List<Organization> A list of organizations that match the given parameters.
     */
    List<Organization> findByIdInAndIsDeletedFalseAndIsActiveTrue(List<Long> ids);

}
