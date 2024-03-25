package com.mdtlabs.coreplatform.userservice.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.Organization;

/**
 * <p>
 * This is the repository class for communicate link between server side and
 * database. This class used to perform all the role module action in database.
 * In query annotation (nativeQuery = true) the below query perform like SQL.
 * Otherwise its perform like HQL default value for nativeQuery FALSE
 * </p>
 *
 * @since Aug 26, 2022
 * @author VigneshKumar
 */
@Repository
public interface OrganizationRepository extends JpaRepository<Organization, Long>   {

    /**
     * Finds a Organization by id and isDeleted.
     * 
     * @param id
     * @return Organization
     */
    Organization findByIdAndIsDeletedFalse(Long id);

    /**
     * Finds a List of Organization by parentOrganization and isDeleted.
     * 
     * @param id
     * @return List<Organization>
     */
    List<Organization> findByParentOrganizationIdAndIsDeletedFalse(Long id);

    /**
     * Finds a Organization by name and isDeleted and isActive.
     * 
     * @param name
     * @param isDeleted
     * @param isActive
     * @return Organization
     */
    Organization findByNameAndFormNameAndIsDeletedAndIsActive(String name,String formName, boolean isDeleted, boolean isActive);

    /**
     * Finds a list of organization by ids.
     * 
     * @param ids
     * @return List<Organization>
     */
    List<Organization> findByIdInAndIsDeletedFalseAndIsActiveTrue(List<Long> ids);
    
}
