package com.mdtlabs.coreplatform.spiceadminservice.accountworkflow.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.model.entity.spice.AccountWorkflow;

/**
 * <p>
 *   This class maintains the connection between Entity and database.
 * </p>
 *
 * @author Jeyaharini T A
 */
@Repository
public interface AccountWorkflowRepository extends JpaRepository<AccountWorkflow, Long> {
    public static final String GET_ACCOUNT_WORKFLOWS = "SELECT accountWorkflow FROM AccountWorkflow"
            + " AS accountWorkflow WHERE (accountWorkflow.countryId = :countryId OR accountWorkflow.countryId IS NULL)"
            + " AND accountWorkflow.isDeleted=false AND accountWorkflow.isActive=true "
            + " AND (:searchTerm IS NULL OR lower(accountWorkflow.name) "
            + " LIKE CONCAT('%',lower(:searchTerm),'%') )";

    /**
     * <p>
     *   To check if there is any account workflow for the given country has the same
     *   name.
     * </p>
     *
     * @param name      {@link String} Name
     * @param countryId Country id
     * @return boolean True or false
     * @author Jeyaharini T A
     */
    public boolean existsByNameIgnoreCaseAndCountryId(String name, long countryId);

    /**
     * <p>
     *   To find the account workflows by country id and search term.
     * </p>
     *
     * @param countryId  Country id
     * @param searchTerm {@link String} Search term
     * @param pageable   {@link Pageable} Pagination details
     * @return {@link Page<AccountWorkflow>} AccountWorkflow Entity
     * @author Jeyaharini T A
     */
    @Query(value = GET_ACCOUNT_WORKFLOWS)
    public Page<AccountWorkflow> getAccountWorkflowsWithPagination(@Param("countryId") long countryId,
                                                                   @Param("searchTerm") String searchTerm,
                                                                   Pageable pageable);

    /**
     * <p>
     *   To find the account workflow by country id.
     * </p>
     *
     * @param countryId  Country id
     * @param searchTerm Search term
     * @return {@link List<AccountWorkflow>} AccountWorkflow Entity
     * @author Jeyaharini T A
     */
    @Query(value = GET_ACCOUNT_WORKFLOWS)
    public List<AccountWorkflow> getAccountWorkflows(@Param("countryId") long countryId,
                                                     @Param("searchTerm") String searchTerm);

    /**
     * <p>
     *   To check the if the given account workflow exists or not.
     * </p>
     *
     * @param id Workflow id
     * @param isDeleted True or false
     * @return {@link AccountWorkflow} AccountWorkflow Entity
     */
    public AccountWorkflow findByIdAndIsDeleted(long id, boolean isDeleted);

    /**
     * <p>
     *   Gets list of account workflows based on workflow Ids.
     * </p>
     *
     * @param workflowIds {@link List<Long>} List of workflow Ids
     * @return {@link List<AccountWorkflow>} List of AccountWorkflow entity
     * @author Niraimathi S
     */
    public List<AccountWorkflow> findByIdInAndIsDeletedFalse(List<Long> workflowIds);

    /**
     * <p>
     *   Gets a clinical workflow by refId
     * </p>
     *
     * @param refId {@link String}
     * @return {@link AccountWorkflow}  AccountWorkflow entity
     */
    public AccountWorkflow findByRefId(String refId);

    /**
     * <p>
     *   Gets a clinical workflow by module type.
     * </p>
     *
     * @param moduleType {@link String} Module type
     * @return {@link List<AccountWorkflow>} List of AccountWorkflow entities
     */
    public List<AccountWorkflow> findByModuleType(String moduleType);

    /**
     * <p>
     *   To check the if the given account workflow exists or not.
     * </p>
     *
     * @param id Workflow id
     * @return {@link AccountWorkflow} AccountWorkflow Entity
     */
    public AccountWorkflow findByIdAndIsDeletedFalse(long id);
}
