package com.mdtlabs.coreplatform.spiceadminservice.labtest.repository;

import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.model.entity.spice.LabTest;

/**
 * This class is a repository class to establish communication between database
 * and server side.
 *
 * @author Niraimathi S
 *
 */
@Repository
public interface LabTestRepository extends JpaRepository<LabTest, Long> {

    public static final String GET_ALL_LABTESTS_WITH_PAGINATION = "select labtest from LabTest as labtest where "
            + "(:countryId is null or labtest.countryId=:countryId) AND labtest.isDeleted=false"
            + " and labtest.tenantId=:tenantId and (:searchTerm is null or "
            + "lower(labtest.name) LIKE CONCAT('%',lower(:searchTerm),'%')) ";

    public static final String GET_ALL_LABTESTS = "select labtest from LabTest as labtest where "
            + "(:countryId is null or labtest.countryId=:countryId) AND labtest.isDeleted=false"
            + " and labtest.tenantId=:tenantId and (:searchTerm is null or "
            + "lower(labtest.name) LIKE CONCAT('%',lower(:searchTerm),'%')) ORDER BY labtest.updatedAt desc ";

    public static final String GET_LABTEST_BY_MANDATORY_FIELDS = "select labtest from LabTest as "
            + "labtest where labtest.countryId=:countryId AND "
            + "labtest.name=:name AND labtest.isDeleted=false order by labtest.updatedAt desc";

    public static final String GET_LABTEST_BY_NAME = "select labtest from LabTest as labtest"
            + " where lower(labtest.name) LIKE CONCAT('%',lower(:searchTerm),'%')"
            + " AND labtest.countryId=:countryId AND labtest.isDeleted=false and "
            + "(:isActive is null or labtest.isActive=:isActive)" + " and lower(labtest.name) NOT LIKE 'other' ";
    public static final String GET_ALL_LABTEST_COUNT = "select count(labtest.id) from LabTest as labtest where "
            + "(:countryId is null or labtest.countryId=:countryId) AND labtest.isDeleted=false"
            + " and labtest.tenantId=:tenantId and (:searchTerm is null or "
            + "lower(labtest.name) LIKE CONCAT('%',lower(:searchTerm),'%'))";

    /**
     * This method retrives a single Labtest details using mandatory fields.
     *
     * @param countryId country id
     * @param name      name of the LabTest Entity.
     * @return LabTest entity
     * @author Niraimathi S
     */
    @Query(value = GET_LABTEST_BY_MANDATORY_FIELDS)
    public LabTest getByFields(@Param(Constants.COUNTRY_ID) long countryId, @Param(FieldConstants.NAME) String name);

    /**
     * Used to retrieve all the labtests in a country.
     *
     * @param countryId - country id
     * @param pageable  - pageable
     * @return List of LabTest entities.
     * @author Niraimathi S
     */
    @Query(value = GET_ALL_LABTESTS)
    public List<LabTest> getAllLabTests(@Param(Constants.SEARCH_TERM_FIELD) String searchTerm,
            @Param(Constants.COUNTRY_ID) Long countryId, @Param(Constants.TENANT_PARAMETER_NAME) Long tenantId,
            Pageable pageable);

    /**
     * Used to retrieve all the labtests in a country.
     *
     * @param searchTerm - search term
     * @param countryId  - country id
     * @param tenantId   - tenant id
     * @return List of LabTest entities.
     * @author Niraimathi S
     */
    @Query(value = GET_ALL_LABTESTS)
    public List<LabTest> getAllLabTests(@Param(Constants.SEARCH_TERM_FIELD) String searchTerm,
            @Param(Constants.COUNTRY_ID) Long countryId, @Param(Constants.TENANT_PARAMETER_NAME) Long tenantId);

    /**
     * Used to retrieve all the labtests count in a country.
     *
     * @param searchTerm - search term
     * @param countryId  - country id
     * @param tenantId   - tenant id
     * @return int - count of labtest entities
     * @author Niraimathi S
     */
    @Query(value = GET_ALL_LABTEST_COUNT)
    public int getAllLabTestCount(@Param(Constants.SEARCH_TERM_FIELD) String searchTerm,
            @Param(Constants.COUNTRY_ID) Long countryId, @Param(Constants.TENANT_PARAMETER_NAME) Long tenantId);

    /**
     * This method is used to get labtest based on the given search name in a
     * country.
     *
     * @param searchTerm - search term
     * @param countryId  - country id
     * @return List of LabTest Entities
     * @author Niraimathi S
     */
    @Query(value = GET_LABTEST_BY_NAME)
    public List<LabTest> searchLabTests(@Param(Constants.SEARCH_TERM_FIELD) String searchTerm,
            @Param(Constants.COUNTRY_ID) Long countryId, @Param(Constants.IS_ACTIVE) Boolean isActive);

    /**
     * This method retrives a single Labtest details using mandatory fields.
     *
     * @return LabTest Entity
     * @author Karthick M
     */
    public LabTest findByCountryIdAndNameAndIsDeleted(long countryId, String name, boolean isDeleted);

    /**
     * This method retrives a single Labtest details.
     *
     * @param labTestId - lab test id
     * @return LabTest Entity
     * @author Karthick M
     */
    public LabTest findByIdAndIsDeleted(Long labTestId, Boolean isDeleted);

    /**
     * Returns LabTest based on name and country id and returns a single labtest.
     *
     * @param searchTerm - search term
     * @param countryId  - country id
     * @return Labtest Entity
     * @author Niraimathi S
     */
    public LabTest findByNameIgnoreCaseAndCountryId(String searchTerm, long countryId);

    /**
     * Finds the labtest by id and isDeleted and order them in  asending
     * @param id
     * @param booleanFalse
     * @return
     */
    public LabTest findByIdAndIsDeletedOrderByDisplayOrderAsc(Long id, Boolean booleanFalse);

    /**
     * Gets a labtests by ids and isDeleted
     * 
     * @param ids
     * @param isDeleted
     * @return list of labtest entites
     */
    public List<LabTest> findByIdInAndIsDeleted(Set<Long> ids, boolean isDeleted);

}
