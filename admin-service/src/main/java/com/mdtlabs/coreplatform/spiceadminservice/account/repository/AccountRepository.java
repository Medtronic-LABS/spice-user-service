package com.mdtlabs.coreplatform.spiceadminservice.account.repository;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.entity.Account;

/**
 * <p>
 *   This repository contains the needed customized functions for account.
 * </p>
 *
 * @author Jeyaharini T A
 *
 */
@Repository
@Transactional
public interface AccountRepository extends JpaRepository<Account, Long> {

    public static final String GET_DEACTIVATED_ACCOUNTS = "SELECT account FROM Account AS account WHERE "
            + " (:searchTerm IS null OR lower(account.name) LIKE CONCAT('%',lower(:searchTerm),'%')) "
            + " AND account.isActive=false AND account.isDeleted = false order by account.updatedBy";

    public static final String GET_ACCOUNTS_BY_NAME = "SELECT account FROM Account as account"
            + " WHERE lower(account.name) LIKE CONCAT('%',lower(:searchTerm),'%')"
            + " AND account.isDeleted=false AND account.isActive=true AND account.country.id=:countryId";

    public static final String GET_ACCOUNT_LIST = "SELECT account FROM Account as account"
            + " WHERE account.country.id=:countryId "
            + " AND account.isDeleted=false and account.isActive=true "
            + " AND (:searchTerm is null or lower(account.name) LIKE CONCAT('%',lower(:searchTerm),'%'))";

    public static final String COUNT_BY_COUNTRY_IDS = "SELECT account.country.id,count(account.id) "
            + " FROM Account as account WHERE account.country.id in (:countryIds) AND account.isDeleted=false"
            + " AND account.isActive=true GROUP BY account.country.id";

    public static final String COUNT_BY_COUNTRY_ID = "SELECT count(account.id) as count FROM Account as account "
            + "WHERE account.country.id=:countryId AND account.isDeleted=false AND account.isActive=true";

    public static final String GET_BY_COUNTRY_ID = "SELECT account FROM Account as account WHERE account.country.id "
            + "IN (:countryId) AND account.isActive=:isActive AND account.isDeleted = false";

    public static final String COUNT_BY_NAME = "SELECT count(account.id) FROM Account as account"
            + " WHERE (:searchTerm is null or lower(account.name) LIKE CONCAT('%',lower(:searchTerm),'%')) "
            + " AND account.isDeleted=false AND account.isActive=true AND account.country.id=:countryId";

    /**
     * <p>
     *   To get the account by id.
     * </p>
     *
     * @param id Account id
     * @param isDeleted True or false
     * @return {@link Account} Account entity
     * @author Jeyaharini T A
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
     * @author Jeyaharini T A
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
     * @author Jeyaharini T A
     */
    @Query(value = GET_DEACTIVATED_ACCOUNTS)
    public Page<Account> getDeactivatedAccountsWithPagination(@Param(Constants.SEARCH_TERM_FIELD) String searchTerm,
                                                              Pageable pageable);

    /**
     * <p>
     *   To get the deactivated accounts.
     * </p>
     *
     * @param searchTerm {@link String} Search term
     * @return {@link List<Account>} List of account entities
     * @author Jeyaharini T A
     */
    @Query(value = GET_DEACTIVATED_ACCOUNTS)
    public List<Account> getDeactivatedAccounts(@Param(Constants.SEARCH_TERM_FIELD) String searchTerm);

    /**
     * <p>
     *   This method is used to get account list.
     * </p>
     *
     * @param searchTerm {@link String} Search term
     * @param countryId {@link Long} country id
     * @param pageable {@link Pageable} Pageable
     * @return {@link List<Account>} List of accounts
     */
    @Query(value = GET_ACCOUNTS_BY_NAME)
    public Page<Account> findAccountList(@Param(Constants.SEARCH_TERM_FIELD) String searchTerm,
                                         @Param(Constants.COUNTRY_ID) Long countryId, Pageable pageable);

    /**
     * <p>
     *   This method is used to get all accounts.
     * </p>
     *
     * @param searchTerm {@link String} Search term
     * @param countryId {@link Long} Country id
     * @param pageable {@link Pageable} Pageable
     * @return List of accounts
     */
    @Query(value = GET_ACCOUNT_LIST)
    public Page<Account> getAccounts(@Param(Constants.SEARCH_TERM_FIELD) String searchTerm,
                                     @Param(Constants.COUNTRY_ID) Long countryId, Pageable pageable);

    /**
     * <p>
     *   Gets count of total accounts present.
     * </p>
     *
     * @param countryId {@link Long}
     * @return Total count of Accounts
     * @author Niraimathi S
     */
    @Query(value = COUNT_BY_COUNTRY_ID)
    public int getCountByCountryId(@Param(Constants.COUNTRY_ID) Long countryId);

    /**
     * <p>
     *   To get count of accounts using country id.
     * </p>
     *
     * @param countryIds {@link List<Long>} Country ID list
     * @return {@link List<Map<Long, Integer>>} Count of Account Entity
     * @author Niraimathi S
     */
    @Query(value = COUNT_BY_COUNTRY_IDS)
    public List<Map<Long, Integer>> getCountByCountryIds(@Param(Constants.COUNTRY_IDS) List<Long> countryIds);

    /**
     * <p>
     *   Get list of account using country id list and isActive status.
     * </p>
     *
     * @param countryIds {@link List<Long>} List of country Ids
     * @param isActive True or false
     * @return {@link List<Long>} List of Account Entity.
     * @author Niraimathi S
     */
    @Query(value = GET_BY_COUNTRY_ID)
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
     * @author Niraimathi S
     */
    public Account findByIdAndTenantIdAndIsActiveAndIsDeleted(Long id, Long tenantId, boolean isActive,
                                                              boolean isDeleted);

    /**
     * <p>
     *   To get account count using name.
     * </p>
     *
     * @param searchTerm {@link String} Account name to search
     * @param countryId {@link Long} Country id
     * @return Account count
     */
    @Query(value = COUNT_BY_NAME)
    public int getAccountsCount(@Param(Constants.SEARCH_TERM_FIELD) String searchTerm,
                                @Param(Constants.COUNTRY_ID) Long countryId);

    /**
     * <p>
     *   Finds account by its tenantId and isActive field.
     * </p>
     *
     * @param tenantId {@link Long} TenantId
     * @param isActive True or false
     * @return {@link Account} Account Entity
     * @author Niraimathi S
     */
    public Account findByTenantIdAndIsDeletedFalseAndIsActive(Long tenantId, boolean isActive);
}
