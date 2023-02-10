package com.mdtlabs.coreplatform.spiceadminservice.operatingunit.service;

import java.util.List;
import java.util.Map;

import javax.validation.Valid;

import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.OperatingUnitDetailsDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ResponseListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SearchRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.Operatingunit;
import com.mdtlabs.coreplatform.common.model.entity.User;

/**
 * <p>
 * This is an interface for operating unit entity. This service interface
 * maintains the CRUD operations for the OperatingUnits.
 * </p>
 *
 * @author VigneshKumar created on Jun 20, 2022
 *
 */
public interface OperatingUnitService {

    /**
     * <p>
     * To get operating unit list with its child organization counts.
     * </p>
     *
     * @param requestDto - request data containing search term, skip, limit, etc.
     * @return ResponseListDTO - List of operating units.
     */
    public ResponseListDTO getOperatingUnitList(RequestDTO requestDto);

    /**
     * <p>
     * To add operating unit admin user.
     * </p>
     *
     * @param user - account admin user details
     * @return User - User entity
     */
    public User addOperatingUnitAdmin(User user);

    /**
     * <p>
     * To update operating unit admin user.
     * </p>
     *
     * @param user - updated user details
     * @return User - user entity
     */
    public User updateOperatingUnitAdmin(@Valid User user);

    /**
     * <p>
     * To delete operating unit admin user.
     * </p>
     *
     * @param requestDto - request data containing user id and tenantId.
     * @return Boolean
     */
    public Boolean deleteOperatingUnitAdmin(CommonRequestDTO requestDto);

    /**
     * <p>
     * To get operating unit list based on a search term and tenant Id.
     * </p>
     *
     * @param requestDto - request details
     * @return Map(String, Object) - List of Operatingunit entites and its count
     */
    public ResponseListDTO getAllOperatingUnits(SearchRequestDTO requestDto);

    /**
     * <p>
     * Gets operating unit details using Id and tenantId.
     * </p>
     *
     * @param requestDto - request data containing Id and tenantId
     * @return Operating unit entity
     */
    public OperatingUnitDetailsDTO getOperatingUnitDetails(CommonRequestDTO requestDto);

    /**
     * <p>
     * Activates or deactivates an operating unit based on list of tenant Ids.
     * </p>
     *
     * @param countryId - Country ID
     * @param accountId - Account ID
     * @param isActive - IsActive Value
     * @return List - List of Operating unit IDs
     */
    public List<Long> activateOrDeactivateOperatingUnits(Long countryId, Long accountId, boolean isActive);

    /**
     * <p>
     * To get count of operating units by country Id and accountId.
     * </p>
     *
     * @param countryId - country Id
     * @param isActive  - isActive status
     * @return Integer - count of Operating units
     */
    public Integer getCount(Long countryId, Long accountId, boolean isActive);

    /**
     * <p>
     * To activate or deactive an operating unit by its Id.
     * </p>
     *
     * @param id       - operating unit id
     * @param isActive - isActive status
     */
    void activateOrDeactivateOperatingUnit(Long id, boolean isActive);

    /**
     * <p>
     * Creates a new OperatingUnit.
     * </p>
     *
     * @param operatingUnit  - operating unit details
     * @return OperatingUnit - OperatingUnit entity
     */
    public Operatingunit createOperatingUnit(Operatingunit operatingUnit);

    /**
     * <p>
     * Creates a new OperatingUnit.
     * </p>
     *
     * @param operatingUnit - operating unit details
     * @return OperatingUnit - OperatingUnit entity
     */
    public Operatingunit updateOperatingUnit(Operatingunit operatingUnit);

    /** <p>
     *   To list of Counts of OUs grouped by account id for the given Country id.
     * </p>
     *
     * @param countryId {@link Long} country id
     * @param isActive True or false
     * @return {@link List} List of OU counts
     */
    public List<Map<String, Object>> getOperatingUnitCounts(Long countryId, boolean isActive);

    /**
     * <p>
     * Gets list of operating unit by country ids.
     * </p>
     *
     * @param list - country list
     * @param booleanTrue - is active
     * @return List - list of operating units
     */
    List<Map<String, Object>> getOperatingUnitCountByAccountIds(List<Long> list, Boolean booleanTrue);
}
