package com.mdtlabs.coreplatform.authservice.service;

import java.util.Set;

/**
 * <p>
 * This an interface class for organization module you can implemented this
 * class in any class.
 * </p>
 *
 * @author Jeyaharini T A created on Feb 03, 2023
 */
public interface OrganizationService {

    /**
     * Gets child organization IDs of an organization.
     *
     * @param tenantId organization tenantId
     * @param formName organization form name
     * @return Map(String, List(Long)) - collection of child organization IDs.
     */
    Set<Long> getChildOrganizations(long tenantId, String formName);

}
