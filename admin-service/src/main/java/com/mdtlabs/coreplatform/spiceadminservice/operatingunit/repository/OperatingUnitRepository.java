package com.mdtlabs.coreplatform.spiceadminservice.operatingunit.repository;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.entity.Operatingunit;

/**
 * <p>
 * This is the repository class for communicate link between server side and
 * database. This class used to perform all the user module action in database.
 * In query annotation (nativeQuery = true) the below query perform like SQL.
 * Otherwise its perform like HQL default value for nativeQuery FALSE
 * </p>
 *
 * @author VigneshKumar created on Jun 20, 2022
 */
@Repository
public interface OperatingUnitRepository extends JpaRepository<Operatingunit, Long> {

    public static String GET_ALL_OPERATING_UNITS = "select operatingUnit from Operatingunit "
            + "as operatingUnit where lower(operatingUnit.name) "
            + " LIKE CONCAT('%',lower(:searchTerm),'%') AND operatingUnit.isDeleted=false AND"
            + "(:countryId is null or operatingUnit.countryId=:countryId) AND (:accountId is null or "
            + "operatingUnit.account.id=:accountId)";

    public static String GET_ALL_OPERATING_UNITS_BY_TENANTS = "select operatingUnit from Operatingunit "
            + "as operatingUnit where (:searchTerm is null or lower(operatingUnit.name) "
            + " LIKE CONCAT('%',lower(:searchTerm),'%')) AND operatingUnit.isDeleted=false AND "
            + "(:countryId is null or operatingUnit.countryId=:countryId) AND (:accountId is null or "
            + "operatingUnit.account.id=:accountId)";

    public static String GET_ALL_OPERATING_UNITS_COUNT = "select count(operatingUnit.id) from Operatingunit "
            + "as operatingUnit where (:searchTerm is null or lower(operatingUnit.name) "
            + " LIKE CONCAT('%',lower(:searchTerm),'%')) AND operatingUnit.isDeleted=false AND "
            + "(:countryId is null or operatingUnit.countryId=:countryId) AND (:accountId is null "
            + "or operatingUnit.account.id=:accountId)";

    public static String COUNT_BY_COUNTRY_AND_ACCOUNT_ID = "select count(operatingUnit.id) from Operatingunit as "
            + "operatingUnit where (:countryId is null or operatingUnit.countryId=:countryId) AND (:accountId "
            + "is null or operatingUnit.account.id=:accountId) AND operatingUnit.isDeleted=false AND "
            + "operatingUnit.isActive=:isActive";

    public static String GET_BY_ACCOUNT_ID_AND_COUNTRY_ID = "select operatingUnit from Operatingunit as "
            + "operatingUnit where operatingUnit.isDeleted=false AND "
            + " (:countryId is null or operatingUnit.countryId=:countryId) AND (:accountId "
            + "is null or operatingUnit.account.id=:accountId) AND " + "operatingUnit.isActive=:isActive";

    public static String COUNT_BY_COUNTRY_IDS = "select operatingUnit.countryId, count(operatingUnit.id) from Operatingunit as operatingUnit where "
            + "operatingUnit.countryId in (:countryIds) AND operatingUnit.isDeleted=false AND operatingUnit.isActive=true group by (operatingUnit.countryId)";

    public static String COUNT_BY_ACCOUNT_IDS = "select operatingUnit.account.id, count(operatingUnit.id) from Operatingunit as operatingUnit where "
            + "operatingUnit.account.id in (:accountIds) AND operatingUnit.isDeleted=false AND operatingUnit.isActive=true group by (operatingUnit.account.id)";

    String COUNT_BY_COUNTRY_ID = "SELECT operatingUnit.account.id as accountId, COUNT(operatingUnit.id) as count "
            + " FROM  Operatingunit as operatingUnit WHERE (:countryId is null OR operatingUnit.countryId=:countryId) "
            + " AND operatingUnit.isDeleted=false AND operatingUnit.isActive=:isActive"
            + " GROUP BY (operatingUnit.account.id)";

    /**
     * To get count of all operating units.
     *
     * @return int - count of operating units
     */
    int countByIsDeletedFalse();

    /**
     * Gets  alist of operating units based on its name.
     *
     * @param searchTerm - search string to search operating units.
     * @param pageable - Pageable object.
     * @return List(Operatingunit) - List of operating units.
     * @author Niraimathi S
     */
    @Query(value = GET_ALL_OPERATING_UNITS)
    List<Operatingunit> findOperatingUnits(@Param(Constants.SEARCH_TERM_FIELD) String searchTerm, @Param(Constants.COUNTRY_ID) Long countryId,
                                           @Param("accountId") Long accountId, Pageable pageable);



    /**
     * To find list of operating units based on country Id or account Id.
     *
     * @param countryId - country Id
     * @param accountId - account Id
     * @param isActive - isActive
     * @return List(Operatingunit) - List of operating Unit entities
     * @author Niraimathi S
     */
    @Query(value = GET_BY_ACCOUNT_ID_AND_COUNTRY_ID)
    List<Operatingunit> findByCountryIdAndAccountIdAndIsActive(@Param(Constants.COUNTRY_ID) Long countryId, @Param("accountId") Long accountId,
                                                               @Param(Constants.IS_ACTIVE) boolean isActive);

    /**
     * Gets an Operating unit entity based on its Id,tenantId, isActive and
     * isDeleted values.
     *
     * @param id        - operating unit Id
     * @param isActive  - isActive
     * @param isDeleted - isDeleted
     * @param tenantId  - tenantId
     * @return Operatingunit - Operatingunit entity
     * @author Niraimathi S
     */
    Operatingunit findByIdAndIsActiveAndIsDeletedAndTenantId(Long id, Boolean isActive, Boolean isDeleted,
                                                             Long tenantId);

    /**
     * Finds an OperatingUnit bu its Id, isDeleted and isActive values
     *
     * @param id       - operatingUnit Id
     * @param isActive - isActive
     * @return Operatingunit - Operatingunit Entity
     * @author Niraimathi S
     */
    Operatingunit findByIdAndIsDeletedFalseAndIsActive(long id, boolean isActive);

    /**
     * To find operating unit by its name
     *
     * @param name - operating unit Name
     * @return Operatingunit - Operatingunit entity
     * @author Niraimathi S
     */
    Operatingunit findByNameIgnoreCaseAndIsDeletedFalse(String name);

    /**
     * Gets list of operatingunits based on country or account id and operating unit name
     *
     * @param searchTerm - search string to search operating units.
     * @param countryId - country Id
     * @param accountId - account Id
     * @param pageable - pagination Details
     * @return List(Operatingunit) - List of operating units.
     */
    @Query(value = GET_ALL_OPERATING_UNITS_BY_TENANTS)
    List<Operatingunit> getOperatingUnits(@Param(Constants.SEARCH_TERM_FIELD) String searchTerm, @Param(Constants.COUNTRY_ID) Long countryId,
                                          @Param("accountId") Long accountId, Pageable pageable);

    /**
     * get totalCount of operating unite
     * @param searchTerm - search string to search operating units.
     * @param tenants - List of tenant Ids
     * @return Integer - count of Operating unit entity
     */
    @Query(value = GET_ALL_OPERATING_UNITS_COUNT)
    int getOperatingUnitsCount(@Param(Constants.SEARCH_TERM_FIELD) String searchTerm, @Param(Constants.COUNTRY_ID) Long countryId,
                               @Param("accountId") Long accountId);

    /**
     * To get operating unit based on tenantId
     * @param id - id
     * @param isActive - isActive
     * @param isDeleted - isDeleted
     * @param tenantId - List of tenantIds
     * @return Operatingunit entity
     */
    Operatingunit findByIdAndIsActiveAndIsDeletedAndTenantId(long id, Boolean isActive, Boolean isDeleted, Long tenantId);

    /**
     * To get list of operating unit based on isactive and list of tenantIds
     *
     * @param isActive - isActive
     * @param tenantIdList - List of tenantIds
     * @return List<Operatingunit> - List of Operatingunit Entities
     */
    List<Operatingunit> findByIsDeletedFalseAndIsActiveAndTenantIdIn(boolean isActive, List<Long> tenantIdList);

    /**
     * To get list of operating unit based on isactive and countryId
     *
     * @param isActive - isActive
     * @param tenantIdList - List of tenantIds
     * @return List<Operatingunit> - List of Operatingunit Entities
     */
    List<Operatingunit> findByIsDeletedFalseAndIsActiveAndCountryId(Boolean isActive, Long organizationId);

    /**
     * To get list of operating unit based on isactive and Account Id
     *
     * @param isActive - isActive
     * @param tenantIdList - List of tenantIds
     * @return List<Operatingunit> - List of Operatingunit Entities
     */
    List<Operatingunit> findByIsDeletedFalseAndIsActiveAndAccountId(Boolean isActive, Long organizationId);

    /**
     * Gets count of operating units by countryId
     *
     * @param countryId - countryId
     * @param isActive - isActive
     * @return Integer - count of Operating unit entity
     *
     */
    @Query(value = COUNT_BY_COUNTRY_AND_ACCOUNT_ID)
    Integer getCount(@Param(Constants.COUNTRY_ID) Long countryId, @Param("accountId") Long accountId,
                     @Param(Constants.IS_ACTIVE) boolean isActive);

    /**
     * Gets count of operatingUnits based on countryId.
     *
     * @param countryIds - List of country Ids
     * @return Map(String, Object) - count of operatingUnits
     * @author Niraimathi S
     */
    @Query(value = COUNT_BY_COUNTRY_IDS)
    public Map<Long, Integer> getCountByCountryIds(@Param(Constants.COUNTRY_IDS) List<Long> countryIds);

    /**
     * Gets count of operatingUnits using accountIds.
     *
     * @param accountIds - List of accountIds
     * @return Map(String, Object) - count of operatingUnits
     * @author Niraimathi S
     */
    @Query(value = COUNT_BY_ACCOUNT_IDS)
    public Map<Long, Integer> getCountByAccountIds(@Param(Constants.ACCOUNT_IDS) List<Long> accountIds);

    /**
     * <p>
     *   To get the list of Counts of OUs grouped by account id for the given Country id.
     * </p>
     *
     * @param countryId {@link Long} country id
     * @param isActive True or false
     * @return {@link List<Map<String, Object>>} List of OU counts
     */
    @Query(value = COUNT_BY_COUNTRY_ID)
    List<Map<String, Object>> getOUCounts(Long countryId, boolean isActive);
}
