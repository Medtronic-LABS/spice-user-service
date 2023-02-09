package com.mdtlabs.coreplatform.spiceadminservice.program.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ProgramListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ProgramRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.Program;
import com.mdtlabs.coreplatform.spiceadminservice.message.SuccessCode;
import com.mdtlabs.coreplatform.spiceadminservice.message.SuccessResponse;
import com.mdtlabs.coreplatform.spiceadminservice.program.service.ProgramService;

/**
 * This class is a controller class to perform operation on Program entity.
 *
 * @author Karthick M
 * 
 */
@RestController
@RequestMapping(value = "/program")
@Validated
public class ProgramController {

	@Autowired
	ProgramService programService;

	/**
	 * This method is used to add a new program.
	 *
	 * @param program request data containing program details
	 * @return program Entity.
	 * @author karthick M
	 */
	@RequestMapping(value="/create" ,method = RequestMethod.POST)
	public SuccessResponse<Program> createProgram(@Valid @RequestBody ProgramRequestDTO program) {
		programService.createProgram(program);
		return new SuccessResponse<>(SuccessCode.PROGRAM_SAVE, HttpStatus.CREATED);
	}

	/**
	 * This method is used to retrieve single program details using programId.
	 *
	 * @param programId program id to get program entity.
	 * @return Program Entity
	 * @author Karthick M
	 */
	@RequestMapping(method = RequestMethod.POST, value = "/details")
	public SuccessResponse<Program> getProgramById(@RequestBody CommonRequestDTO requestDTO) {
		return new SuccessResponse<Program>(SuccessCode.GET_PROGRAM, 
			programService.getProgramDetails(requestDTO), HttpStatus.OK);
	}

	/**
	 * This method is used to retrieve single program details using programId.
	 *
	 * @param request request data
	 * @return Program Entity
	 * @author Karthick M
	 */
	@RequestMapping(method = RequestMethod.POST, value = "/list")
	public SuccessResponse<List<ProgramListDTO>> getPrograms(@RequestBody RequestDTO request) {
        Map<String, Object> response = programService.getAllPrograms(request);
        List<ProgramListDTO> programs = response.containsKey(Constants.DATA)
                ? (List<ProgramListDTO>) response.get(Constants.DATA)
                : new ArrayList<>();
        Integer totalCount = (response.containsKey(Constants.COUNT) && !Objects.isNull(response.get(Constants.COUNT)))
                ? Integer.parseInt(response.get(Constants.COUNT).toString())
                : null;
        return new SuccessResponse(SuccessCode.GET_PROGRAM, programs, totalCount
            , HttpStatus.OK);
	}

	/**
	 * Used to soft delete a program.
	 *
	 * @param programId - program id
	 * @return Boolean - true or false
	 * @author Karthick M
	 */
	@RequestMapping(value = "/remove", method = RequestMethod.DELETE)
	public SuccessResponse removeProgram(@RequestBody CommonRequestDTO requestDTO) {
		programService.removeProgram(requestDTO);
		return new SuccessResponse(SuccessCode.PROGRAM_DELETE, HttpStatus.OK);
	}

	/**
	 * Used to update a program detail like name, etc.,
	 *
	 * @param program - entity
	 * @return program Entity
	 * @author Karthick M
	 */
	@RequestMapping(value="/update", method = RequestMethod.PATCH)
	public SuccessResponse<Program> updateProgram(@RequestBody ProgramRequestDTO program) {
		programService.updateProgram(program);
		return new SuccessResponse<>(SuccessCode.PROGRAM_STATUS_UPDATE, HttpStatus.OK);
	}
	
    /**
    * Gets list of programs using list of site Ids.
    *
    * @param siteIds List of siteIds
    * @return List of Program Entities
    */
	@PostMapping("/get-by-site-ids")
	public List<Program> getProgramsBySiteIds(@RequestBody List<Long> siteIds) {
		return programService.getProgramsBySiteIds(siteIds);
	}

}
