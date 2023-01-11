package com.mdtlabs.coreplatform.spiceadminservice.program.service;

import java.util.List;
import java.util.Map;

import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ProgramDetailsDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ProgramRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.Program;


/**
 * This is an interface to perform any actions in Program entities.
 *
 * @author Karthick M
 */
public interface ProgramService {

    /**
     * Creates a new program.
     *
     * @param program entity
     * @return Program entity
     */
    Program createProgram(ProgramRequestDTO program);

    /**
     * Gets a program details based on id.
     *
     * @param id - program id
     * @return Program entity
     */
    Program getProgramById(Long id, Long tenantId, Boolean isDeleted);

    /**
     * Updates the program.
     *
     * @param program entity
     * @return Program entity
     */
    Program updateProgram(ProgramRequestDTO program);

    /**
     * Soft delete the program.
     *
     * @param id program id
     * @return boolean true or false
     */
    boolean removeProgram(CommonRequestDTO requestDTO);

    /**
     * Gets all the program based on request object.
     *
     * @param requestObject - request dto
     * @return Map(String, Object) - program list
     */
    Map<String, Object> getAllPrograms(RequestDTO requestObject);

    
    /**
    * Gets list of programs using list of site Ids.
    *
    * @param siteIds List of siteIds
    * @return List of Program Entities
    */
	List<Program> getProgramsBySiteIds(List<Long> siteIds);
	
	/**
	 * TO get a single program details using, Id and its tenantId
	 * 
	 * @param requestDTO - request object
	 * @return ProgramDetailsDTO - Program Entity
	 */
	public ProgramDetailsDTO getProgramDetails(CommonRequestDTO requestDTO);

}
