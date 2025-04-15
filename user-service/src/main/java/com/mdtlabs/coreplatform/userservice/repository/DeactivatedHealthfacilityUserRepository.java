package com.mdtlabs.coreplatform.userservice.repository;

import com.mdtlabs.coreplatform.userservice.model.DeactivatedHealthFacilityUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * <p>
 * This is the repository class for communicate link between server side and
 * database. This class used to perform all the DeactivatedHealthfacilityUser module action in
 * database. In query annotation (nativeQuery = true) the below query perform
 * like SQL. Otherwise its perform like HQL default value for nativeQuery FALSE.
 * </p>
 *
 * @author Dhanalakshmi M created on Apr 18, 2025
 */
@Repository
public interface DeactivatedHealthfacilityUserRepository extends JpaRepository<DeactivatedHealthFacilityUser, Long> {

    /**
     * This method is used to find an DeactivatedHealthFacilityUser by its id.
     *
     * @param hfId      The id of the hfId.
     * @return DeactivatedHealthFacilityUser The DeactivatedHealthFacilityUser that matches the given parameters.
     */
    DeactivatedHealthFacilityUser findByHealthFacilityId(Long hfId);
}
