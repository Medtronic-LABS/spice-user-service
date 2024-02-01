package com.mdtlabs.coreplatform.userservice.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.Village;

/**
 * <p>
 * This is the repository class for communicate link between server side and
 * database. This class used to perform all the role module action in database.
 * In query annotation (nativeQuery = true) the below query perform like SQL.
 * Otherwise its perform like HQL default value for nativeQuery FALSE
 * </p>
 *
 * @since Dec 26, 2023
 * @author Karthick M
 */
@Repository
public interface VillageRepository extends JpaRepository<Village, Long> {

    /**
     * Finds a villages by ids
     * 
     * @param linkedVillageIds
     * @param b
     * @param c
     * @return
     */
    List<Village> findByIdInAndIsDeletedAndIsActive(List<Long> linkedVillageIds, boolean isDeleted, boolean isActive);

}
