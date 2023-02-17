package com.mdtlabs.coreplatform.spiceadminservice.account.repository;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.entity.Account;

/**
 * <p>
 *   This repository contains the needed customized functions for account.
 * </p>
 *
 * @author Jeyaharini T A created on Feb 7, 2023
 *
 */
@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {

    public static final String GET_DEACTIVATED_ACCOUNTS = "SELECT account FROM Account AS account WHERE "
        + " (:searchTerm IS null OR lower(account.name) LIKE CONCAT('%',lower(:searchTerm),'%')) "
        + " AND (:countryId IS NULL or account.country.id=:countryId) AND account.isActive=false AND "
        + "account.isDeleted = false";

    public static final String GET_ACCOUNT_LIST = "SELECT account FROM Account as account"
        + " WHERE account.country.id=:countryId "
        + " AND account.isDeleted=false and account.isActive=true "
        + " AND (:searchTerm is null or lower(account.name) LIKE CONCAT('%',lower(:searchTerm),'%'))";

    public static final String COUNT_BY_COUNTRY_ID = "SELECT count(account.id) as count FROM Account as account "
        + "WHERE account.country.id=:countryId AND account.isDeleted=false AND account.isActive=true";

    public static final String GET_BY_COUNTRY_IDS = "SELECT account FROM Account as account WHERE account.country.id "
        + "IN (:countryId) AND account.isActive=:isActive AND account.isDeleted = false";
    
    public static String COUNT_BY_ACCOUNT_ID = "SELECT account.country.id as countryId, COUNT(account.id) AS count "
        + "FROM Account as account WHERE account.country.id in :list AND account.isDeleted=false AND "
        + "account.isActive=:booleanTrue GROUP BY account.country.id";

    /**
     * <p>
     *   To get the account by id.
     * </p>
     *
     * @param id Account id
     * @param isDeleted True or false
     * @return {@link Account} Account entity
     */
    public Account findByIdAndIsDeleted(long id, boolean isDeleted);

    /**
     * <p>
     *   To get the account by id.
     * </p>
     *
     * @param id Account id
     * @param isActive True or false
     * @param isDeleted True or false
     * @return {@link Account} Account entity
     */
    public Account findByIdAndIsActiveAndIsDeleted(long id, boolean isActive, boolean isDeleted);

    /**
     * <p>
     *   To get the deactivated accounts with pagination.
     * </p>
     *
     * @param searchTerm {@link String} search term
     * @param pageable {@link Pageable} pageable
     * @return Page of account entities
     */
    @Query(value = GET_DEACTIVATED_ACCOUNTS)
    public Page<Account> getDeactivatedAccounts(@Param(Constants.SEARCH_TERM_FIELD) String searchTerm,
        @Param(Constants.COUNTRY_ID) Long countryId, Pageable pageable);

    /**
     * <p>
     *   This method is used to get account list.
     * </p>
     *
     * @param searchTerm {@link String} Search term
     * @param countryId {@link Long} country id
     * @param pageable {@link Pageable} Pageable
     * @return {@link List} List of accounts
     */
    @Query(value = GET_ACCOUNT_LIST)
    public Page<Account> findAccountList(@Param(Constants.SEARCH_TERM_FIELD) String searchTerm,
        @Param(Constants.COUNTRY_ID) Long countryId, Pageable pageable);
    
    /**
     * <p>
     *   Gets count of total accounts present.
     * </p>
     *
     * @param countryId {@link Long}
     * @return Total count of Accounts
     */
    @Query(value = COUNT_BY_COUNTRY_ID)
    public int getCountByCountryId(@Param(Constants.COUNTRY_ID) Long countryId);

    /**
     * <p>
     *   Get list of account using country id list and isActive status.
     * </p>
     *
     * @param countryIds {@link List} List of country Ids
     * @param isActive True or false
     * @return {@link List} List of Account Entity.
     */
    @Query(value = GET_BY_COUNTRY_IDS)
    public List<Account> findAccountByCountryIdAndIsActive(@Param(Constants.COUNTRY_ID) List<Long> countryIds,
        @Param(Constants.IS_ACTIVE) boolean isActive);

    /**
     * <p>
     *   Gets account by tenantId,isDeleted and isActive fields.
     * </p>
     *
     * @param id {@link Long} Account id
     * @param tenantId {@link Long} Tenant Id
     * @param isActive  True or false
     * @param isDeleted True or false
     * @return {@link Account} Account entity
     */
    public Account findByIdAndTenantIdAndIsActiveAndIsDeleted(Long id, Long tenantId, boolean isActive,
        boolean isDeleted);
    
    /**
     * <p>
     *   Finds account by its tenantId and isActive field.
     * </p>
     *
     * @param tenantId {@link Long} TenantId
     * @param isActive True or false
     * @return {@link Account} Account Entity
     */
    public Account findByTenantIdAndIsDeletedFalseAndIsActive(Long tenantId, boolean isActive);

    /**
     * <p>
     * Gets Account count by country ids and is active.
     * </p>
     *
     * @param list - account list
     * @param booleanTrue - is active
     * @return List - list of account entity
     */
    @Query(value = COUNT_BY_ACCOUNT_ID)
    public List<Map<String, Object>> getAccountCountByCountryIds(List<Long> list, Boolean booleanTrue);

    /**
     * <p>
     * Check if a Account exists by name and isDeleted.
     * </p>
     *
     * @param name - Account  name 
     * @return boolean - true or false
     */
    public boolean existsByNameIgnoreCaseAndIsDeletedFalse(String name);
    
    /**
     * <p>
     * Check if a Account exists by name while update.
     * </p>
     *
     * @param name
     * @param id
     * @return boolean - true or false
     */
    public boolean existsByNameIgnoreCaseAndIsDeletedFalseAndIdNot(String name, Long id);
    
   
}
