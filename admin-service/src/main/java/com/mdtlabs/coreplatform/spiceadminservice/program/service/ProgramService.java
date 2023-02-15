package com.mdtlabs.coreplatform.spiceadminservice.program.service;

import java.util.List;
import java.util.Map;

import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ProgramDetailsDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ProgramRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.Program;

/**
 * <p>
 * This is an interface to perform any actions in Program entities.
 * </p>
 *
 * @author Karthick M created on Jun 30, 2022
 */
public interface ProgramService {

    /**
     * <p>
     * Creates a new program.
     * </p>
     *
     * @param program entity
     * @return Program entity
     */
    public Program createProgram(ProgramRequestDTO program);

    /**
     * <p>
     * Gets a program details based on id.
     * </p>
     *
     * @param id - program id
     * @return Program entity
     */
    public Program getProgramById(Long id, Long tenantId, Boolean isDeleted);

    /**
     * <p>
     * Updates the program.
     * </p>
     *
     * @param program entity
     * @return Program entity
     */
    public Program updateProgram(ProgramRequestDTO program);

    /**
     * <p>
     * Soft delete the program.
     * </p>
     *
     * @param requestDto program requestDTO
     * @return boolean true or false
     */
    public boolean removeProgram(CommonRequestDTO requestDto);

    /**
     * <p>
     * Gets all the program based on request object.
     * </p>
     *
     * @param requestObject - request dto
     * @return Map(String, Object) - program list
     */
    public Map<String, Object> getAllPrograms(RequestDTO requestObject);

    /**
     * <p>
     * Gets list of programs using list of site Ids.
     * </p>
     *
     * @param siteIds List of siteIds
     * @return List of Program Entities
     */
    public List<Program> getProgramsBySiteIds(List<Long> siteIds);
	
    /**
     * <p>
     * TO get a single program details using, Id and its tenantId.
     * </p>
     *
     * @param requestDto - request object
     * @return ProgramDetailsDTO - Program Entity
     */
    public ProgramDetailsDTO getProgramDetails(CommonRequestDTO requestDto);

}
