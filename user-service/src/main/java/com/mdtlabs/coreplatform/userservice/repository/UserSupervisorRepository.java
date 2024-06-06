package com.mdtlabs.coreplatform.userservice.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.UserSupervisor;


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
public interface UserSupervisorRepository extends JpaRepository<UserSupervisor, Long> {

    /**
     * Finds UserSupervisors by userids
     * 
     * @param ids
     * @return List<UserSupervisor>
     */
    List<UserSupervisor> findByUserIdInAndIsDeletedFalseAndIsActiveTrue(List<Long> ids);

    /**
     * Finds UserSupervisor userId.
     * 
     * @param id
     * @return UserSupervisor
     */
    UserSupervisor findByUserIdAndIsDeletedFalseAndIsActiveTrue(Long id);

    /**
     * Find user supervisor by supervisor id and tenantIds
     * 
     * @param supervisorId
     * @param teanatIds
     * @return List<UserSupervisor>
     */
    List<UserSupervisor> findBySupervisorIdAndTenantIdInAndIsDeletedAndIsActive(Long supervisorId, List<Long> tenantIds, boolean isDeleted, boolean isActive);

    /**
     * Find user suerId by supervisor id and tenantIds
     *
     * @param userId userid
     * @param tenantIds List of tenantIds
     * @return List<UserSupervisor>
     */
    List<UserSupervisor> findByUserIdAndTenantIdInAndIsDeletedAndIsActive(Long userId, List<Long> tenantIds, boolean isDeleted, boolean isActive);

}
