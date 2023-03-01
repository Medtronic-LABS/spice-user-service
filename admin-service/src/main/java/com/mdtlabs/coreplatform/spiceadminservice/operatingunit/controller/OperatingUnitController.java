package com.mdtlabs.coreplatform.spiceadminservice.operatingunit.controller;

import java.util.List;
import java.util.Objects;

import javax.validation.Valid;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mdtlabs.coreplatform.common.annotations.UserTenantValidation;
import com.mdtlabs.coreplatform.common.logger.Logger;
import com.mdtlabs.coreplatform.common.model.dto.UserDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.OperatingUnitDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.OperatingUnitDetailsDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.OperatingUnitListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ResponseListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SearchRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.UserDetailsDTO;
import com.mdtlabs.coreplatform.common.model.entity.Operatingunit;
import com.mdtlabs.coreplatform.common.model.entity.User;
import com.mdtlabs.coreplatform.spiceadminservice.message.SuccessCode;
import com.mdtlabs.coreplatform.spiceadminservice.message.SuccessResponse;
import com.mdtlabs.coreplatform.spiceadminservice.operatingunit.service.OperatingUnitService;

/**
 * <p>
 * This controller class handles all the API requests for operating unit entity.
 * </p>
 *
 * @author VigneshKumar created on Jun 20, 2022
 *
 */
@RestController
@RequestMapping("/operating-unit")
@Validated
public class OperatingUnitController {
	
	@Autowired
	private OperatingUnitService operatingUnitService;
	
	private ModelMapper modelMapper = new ModelMapper();
	
	/**
	 * <p>
	 * To get Operating unit list with its child organization counts.
	 * </p>
	 *
	 * @param requestDto - request data containing search term, skip, limit, etc.,
	 * @return List(OperatingUnitListDTO) - List of operating units.
	 */
    @UserTenantValidation
	@PostMapping("/list")
	public SuccessResponse<List<OperatingUnitListDTO>> getOperatingUnitList(
		@RequestBody RequestDTO requestDto) {
	    Logger.logInfo("In Operating unit controller, getting operating unit list");
	    ResponseListDTO response = operatingUnitService.getOperatingUnitList(requestDto);
        if (Objects.isNull(response.getTotalCount()) || 0L == response.getTotalCount()) {
            return new SuccessResponse(SuccessCode.GOT_OU, response.getData(), HttpStatus.OK);
		}
        return new SuccessResponse(SuccessCode.GOT_OU, response.getData(), response.getTotalCount(), HttpStatus.OK);
	}

    /**
     * <p>
     * To get all operating unit details.
     * </p>
     *
     * @param requestDto - search request containing operating unit search term
     * @return List - list of Entity
     */
    @UserTenantValidation
    @PostMapping("/all")
    public SuccessResponse<List<OperatingUnitDTO>> getAllOperatingUnits(@RequestBody SearchRequestDTO requestDto) {
        Logger.logInfo("In Operating unit controller, getting operating unit list");
        ResponseListDTO response = operatingUnitService.getAllOperatingUnits(requestDto);
        if (Objects.isNull(response.getTotalCount()) || 0L == response.getTotalCount()) {
            return new SuccessResponse(SuccessCode.GOT_OU, response.getData(), HttpStatus.OK);
        }
        return new SuccessResponse(SuccessCode.GOT_OU, response.getData(), response.getTotalCount(), HttpStatus.OK);
    }

    /**
     * <p>
     * To get operating unit details.
     * </p>
     *
     * @param commonRequestDto - request data containing operating unit ID and its tenant ID etc.,
     * @return OperatingUnitDetailsDTO - Operating unit Details
     */
    @UserTenantValidation
    @PostMapping("/details")
    public SuccessResponse<OperatingUnitDetailsDTO> getOperatingUnitDetails(
        @RequestBody CommonRequestDTO commonRequestDto) {
        Logger.logInfo("In Operating unit controller, getting operating unit details");
        return new SuccessResponse<>(SuccessCode.GOT_OU,
                operatingUnitService.getOperatingUnitDetails(commonRequestDto), HttpStatus.OK);
    }

    /**
     * <p>
     * To add operating unit admin user.
     * </p>
     *
     * @param user - operating unit admin user details
     * @return User - User entity
     */
    @UserTenantValidation
    @PostMapping("/user-add")
    public SuccessResponse<User> addAccountAdmin(@RequestBody @Valid UserDetailsDTO userDto) {
        operatingUnitService.addOperatingUnitAdmin(modelMapper.map(userDto, User.class));
        Logger.logInfo("In Operating unit controller, adding Operating unit admin");
        return new SuccessResponse<>(SuccessCode.OU_ADMIN_SAVE, HttpStatus.CREATED);
    }

    /**
     * <p>
     * To update operating unit details.
     * </p>
     *
     * @param operatingUnit - OU details to update
     * @return Operatingunit entity
     */
    @UserTenantValidation
    @PutMapping("/update")
    public SuccessResponse<Operatingunit> updateOperatingUnit(@RequestBody OperatingUnitDTO operatingUnitDto) {
        Logger.logInfo("In Operating unit controller, updating Operating unit");
        operatingUnitService.updateOperatingUnit(modelMapper.map(operatingUnitDto, Operatingunit.class));
        return new SuccessResponse<>(SuccessCode.OU_UPDATE, HttpStatus.OK);
    }

    /**
     * <p>
     * To update operating unit admin user.
     * </p>
     *
     * @param user - updated user details
     * @return User - user entity
     */
    @PutMapping("/user-update")
    public SuccessResponse<User> updateOperatingUnitAdmin(@RequestBody @Valid UserDetailsDTO userDto) {
        Logger.logInfo("In Operating unit controller, adding Operating unit admin");
        operatingUnitService.updateOperatingUnitAdmin(modelMapper.map(userDto, User.class));
        return new SuccessResponse<>(SuccessCode.OU_ADMIN_UPDATE, HttpStatus.OK);
    }

    /**
     * <p>
     * To delete operating unit admin user.
     * </p>
     *
     * @param commonRequestDTO - request data containing user id and tenantId.
     * @return Boolean
     */
    @UserTenantValidation
    @DeleteMapping("/user-remove")
    public SuccessResponse<User> deleteOperatingUnitAdmin(@RequestBody CommonRequestDTO commonRequestDTO) {
        Logger.logInfo("In Operating unit controller, removing Operating unit admin");
        operatingUnitService.deleteOperatingUnitAdmin(commonRequestDTO);
        return new SuccessResponse<>(SuccessCode.OU_ADMIN_DELETE, HttpStatus.OK);
    }

    /**
     * <p>
     * Creates an operating unit.
     * </p>
     *
     * @param operatingUnit - operating unit details
     * @return Operatingunit - operating unit entity
     */
    @PostMapping("/create")
    public Operatingunit createOperatingUnit(@RequestBody @Valid OperatingUnitDTO operatingUnitDto) {
        Logger.logInfo("In Operating unit controller, creating Operating unit");
        return operatingUnitService.createOperatingUnit(modelMapper.map(operatingUnitDto, Operatingunit.class));
    }
}
