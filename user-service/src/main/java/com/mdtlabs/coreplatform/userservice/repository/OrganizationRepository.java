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

    Organization findByIdAndIsDeletedFalse(Long id);

    List<Organization> findByParentOrganizationIdAndIsDeletedFalse(Long id);

    Organization findByNameAndIsDeletedAndIsActive(String name, boolean b, boolean c);
    
}
