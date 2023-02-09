package com.mdtlabs.coreplatform.spiceadminservice.program.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.google.common.reflect.TypeToken;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataConflictException;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ProgramDetailsDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ProgramListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ProgramRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.Program;
import com.mdtlabs.coreplatform.common.model.entity.Site;
import com.mdtlabs.coreplatform.common.util.Pagination;
import com.mdtlabs.coreplatform.spiceadminservice.program.repository.ProgramRepository;
import com.mdtlabs.coreplatform.spiceadminservice.program.service.ProgramService;
import com.mdtlabs.coreplatform.spiceadminservice.site.service.SiteService;

/**
 * This class implements the Program interface and contains actual business
 * logic to perform operations on Program entity.
 *
 * @author Karthick M
 *
 */
@Service
public class ProgramServiceImpl implements ProgramService {

	@Autowired
	private ProgramRepository programRepository;
	
	@Autowired
    SiteService siteService;

	private ModelMapper mapper = new ModelMapper();

	/**
	* {@inheritDoc}
	*/
	public Program createProgram(ProgramRequestDTO programDto) {
        if (Objects.isNull(programDto)) {
            throw new BadRequestException(12006);
        }
        Program existingProgram = programRepository.findByNameAndTenantIdAndIsDeleted(programDto.getName(),
            programDto.getTenantId(), false);
        if (!Objects.isNull(existingProgram)) {
            throw new DataConflictException(13002);
        }
        Program program = new Program();
        program.setName(programDto.getName());
        program.setTenantId(programDto.getTenantId());
        program.setCountry(programDto.getCountry());
        if (!Objects.isNull(programDto.getSites()) && !programDto.getSites().isEmpty()) {
            Set<Site> sites = siteService.getSiteByIds(programDto.getSites());
            if (!Objects.isNull(sites)) {
                program.setSites(sites);
            }
        }
        return programRepository.save(program);
	}

	/**
	 * {@inheritDoc}
	 */
	public Program getProgramById(Long id, Long tenantId, Boolean isDeleted) {
		Program program = programRepository.findByIdAndIsDeletedAndTenantId(id, Boolean.FALSE, tenantId);
		if (Objects.isNull(program)) {
			throw new DataNotFoundException(13001);
		}
		return program;
	}

	/**
	 * {@inheritDoc}
	 */
	public boolean removeProgram(CommonRequestDTO requestDTO) {
		Program program = getProgramById(requestDTO.getId(), requestDTO.getTenantId(), Boolean.FALSE);
		program.setDeleted(true);
		return !Objects.isNull(programRepository.save(program));
	}

	/**
     * {@inheritDoc}
     */
    public ProgramDetailsDTO getProgramDetails(CommonRequestDTO requestDTO) {
        if (Objects.isNull(requestDTO.getId()) || Objects.isNull(requestDTO.getTenantId())) {
            throw new DataNotAcceptableException(12012);
        }
        Program program = getProgramById(requestDTO.getId(), requestDTO.getTenantId(), Boolean.FALSE);      
          
        return !Objects.isNull(program) ? mapper.map(program, ProgramDetailsDTO.class) : null;
    }
	
	/**
	 * {@inheritDoc}
	 */
    public Program updateProgram(ProgramRequestDTO updatedProgram) {
        if (Objects.isNull(updatedProgram)) {
            throw new BadRequestException(12001);
        }
        if (!Objects.isNull(updatedProgram.getName())) { // check name from request data
            throw new DataNotAcceptableException(13004);
        }
        Program existingProgram = programRepository.findByIdAndIsDeleted(updatedProgram.getId(), false);
        if (Objects.isNull(existingProgram)) {
            throw new DataNotFoundException(13001);
        }
        if (!Objects.isNull(updatedProgram.getSites()) && !updatedProgram.getSites().isEmpty()) {
            Set<Site> sites = siteService.getSiteByIds(updatedProgram.getSites());
            if (!Objects.isNull(sites)) {
                existingProgram.setSites(sites);
            }
        }
        if (!Objects.isNull(updatedProgram.getDeletedSites()) && !updatedProgram.getDeletedSites().isEmpty()) {
            Set<Site> sites = siteService.getSiteByIds(updatedProgram.getDeletedSites());
            if (!Objects.isNull(sites)) {
                existingProgram.setDeletedSites(sites);
            }
        }
        existingProgram.setActive(updatedProgram.isActive());
        return programRepository.save(existingProgram);
    }

	/**
	 * {@inheritDoc}
	 */
    public Map<String, Object> getAllPrograms(RequestDTO requestDTO) {
        if (Objects.isNull(requestDTO.getTenantId())) {
            throw new DataNotAcceptableException(26013);
        }
        Integer totalCount = 0;
        Pageable pageable = Pagination.setPagination(requestDTO.getSkip(), requestDTO.getLimit());

        String formattedSearchTerm = requestDTO.getSearchTerm();
        if (Objects.isNull(requestDTO.getSearchTerm()) && 0 < requestDTO.getSearchTerm().length()) {
            formattedSearchTerm = requestDTO.getSearchTerm().replaceAll(Constants.SEARCH_TERM, "");
        }

        List<Program> programs = programRepository.getAllProgram(formattedSearchTerm, requestDTO.getCountryId(),
            requestDTO.getTenantId(), pageable);
        mapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
        List<ProgramListDTO> programDtos = !Objects.isNull(programs)
            ? mapper.map(programs, new TypeToken<List<ProgramListDTO>>() {
            }.getType())
            : null;
        totalCount = requestDTO.getSearchTerm().isBlank()
            ? programRepository.countByCountryIdAndTenantId(requestDTO.getCountryId(), requestDTO.getTenantId())
            : programRepository.getProgramCountWithSearchTerm(formattedSearchTerm, requestDTO.getCountryId(),
                requestDTO.getTenantId());

        return Map.of(Constants.COUNT, totalCount, Constants.DATA, programDtos);

    }
	
	/**
	 * {@inheritDoc}
	 */
    public List<Program> getProgramsBySiteIds(List<Long> siteIds) {
        return programRepository.findProgramsBySiteIds(siteIds);
    }

}
