package com.mdtlabs.coreplatform.spiceadminservice.operatingunit.service;

import java.util.List;
import java.util.Map;

import javax.validation.Valid;

import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.OperatingUnitDetailsDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SearchRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.Operatingunit;
import com.mdtlabs.coreplatform.common.model.entity.User;

/**
 * This is an interface for operatingUnit entity. This service interface
 * maintains the CRUD operations for the OperatingUnits.
 *
 * @author Niraimathi S
 *
 */
public interface OperatingUnitService {

    /**
     * To get Operating unit list with its child organization counts.
     *
     * @param requestDto - request data containing search term, skip, limit, etc.
     * @return List(OperatingUnitListDTO) - List of operating units.
     * @author Niraimathi S
     */
    Map<String, Object> getOperatingUnitList(RequestDTO requestDto);

    /**
     * To add operating unit admin user.
     * 
     * @param user - account admin user details
     * @return User - User entity
     * @author Niraimathi S
     */
    User addOUAdmin(User user);

    /**
     * To update operating unit admin user.
     * 
     * @param user - updated user details
     * @return User - user entity
     * @author Niraimathi S
     */
    User updateOUAdmin(@Valid User user);

    /**
     * To delete operating unit admin user.
     * 
     * @param requestDTO - request data containing user id and tenantId.
     * @return Boolean
     * @author Niraimathi S
     */
    Boolean deleteOUAdmin(CommonRequestDTO requestDTO);

    /**
     * To get operating unit list based on a search term and tenant Id.
     * 
     * @param requestDto - request details
     * @return Map(String, Object) - List of Operatingunit entites and its count
     * @author Niraimathi S
     */
    Map<String, Object> getAllOperatingUnits(SearchRequestDTO requestDto);

    /**
     * Gets operating unit details using Id and tenantId.
     * 
     * @param requestDTO - request data containing Id and tenantId
     * @return Operating unit entity
     */
    OperatingUnitDetailsDTO getOUDetails(CommonRequestDTO requestDTO);

    /**
     * Activates or deactivates an operating unit based on list of tenant Ids.
     * 
     * @param tenantIdList - list of tenantId
     * @param isActive   - isActive status
     */
    List<Long> activateOrDeactivateOUs(Long countryId, Long accountId, boolean isActive);

    /**
     * To get count of operating units by country Id and accountId.
     * 
     * @param countryId - country Id
     * @param isActive  - isActive status
     * @return Integer - count of Operating units
     */
    public Integer getCount(Long countryId, Long accountId, boolean isActive);

    /**
     * TO activate or deactive an operating unit by its Id.
     * 
     * @param id       - operating unit id
     * @param isActive - isActive status
     * @author Niraimathi S
     */
    void activateOrDeactivateOU(long id, boolean isActive);

    /**
     * Creates a new OperatingUnit.
     * 
     * @param operatingUnit  - operating unit details
     * @return OperatingUnit - OperatingUnit entity
     * @author Niraimathi S
     */
    Operatingunit createOperatingUnit(Operatingunit operatingUnit);

    /**
     * Gets count of operatingUnits based on countryId.
     * 
     * @param countryIds - List of country Ids
     * @return Map(String, Object) - count of OperatingUnits
     * @author Niraimathi S
     */
    public Map<Long, Integer> getCountByCountryIds(List<Long> countryIds);
    
    /**
     * Gets count of operatingUnits based on accountId.
     * 
     * @param accountIds - List of account Ids
     * @return Map(String, Object) - count of OperatingUnits
     * @author Niraimathi S
     */
    public Map<Long, Integer> getCountByAccountIds(List<Long> accountIds);

    /**
     * Creates a new OperatingUnit.
     * 
     * @param operatingUnit - operating unit details
     * @return OperatingUnit - OperatingUnit entity
     * @author Nandhakumar Karthikeyan
     */
    Operatingunit updateOperatingUnit(Operatingunit operatingUnitReqDTO);

    /** <p>
     *   To list of Counts of OUs grouped by account id for the given Country id.
     * </p>
     *
     * @param countryId {@link Long} country id
     * @param isActive True or false
     * @return {@link List<Map<String, Object>>} List of OU counts
     */
    public List<Map<String, Object>> getOUCounts(Long countryId, boolean isActive);
}
