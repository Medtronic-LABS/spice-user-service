package com.mdtlabs.coreplatform.authservice.repository;

import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.model.entity.Organization;

/**
 * <p>
 * This is the repository class for communicate link between server side and
 * database. This class used to perform all the organization module action in
 * database. In query annotation (nativeQuery = true) the below query perform
 * like SQL. Otherwise its perform like HQL default value for nativeQuery FALSE
 * </p>
 *
 * @author Jeyaharini T A created on Feb 03, 2023
 */
@Repository
public interface OrganizationRepository extends JpaRepository<Organization, Long> {

    /**
     * To get organizations by its parent organization id.
     *
     * @param tenantId
     * @return
     */
    List<Organization> findByParentOrganizationId(long tenantId);

    /**
     * To get list of organizations by its parent organization id's.
     *
     * @param childOrgIds
     * @return
     */
    List<Organization> findByParentOrganizationIdIn(Set<Long> childOrgIds);

}
