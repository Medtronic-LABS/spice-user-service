package com.mdtlabs.coreplatform.spiceadminservice.labtestresultranges.service;

import java.util.List;
import java.util.Map;

import com.mdtlabs.coreplatform.common.model.dto.spice.LabTestResultRangeDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.LabTestResultRangeRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.LabTestResultRange;

/**
 * <p>
 * This interface maintains the CRUD operation for lab test result range.
 * </p>
 *
 * @author Jeyaharini T A created on Feb 7, 2023
 */
public interface LabTestResultRangesService {

	/**
	 * <p>
	 * To add the list of lab test result range.
	 * </p>
	 *
	 * @param labTestResultRangeDto entity
	 * @return List of added LabTestResultRange
	 */
	public List<LabTestResultRange> addLabTestResultRanges(LabTestResultRangeRequestDTO labTestResultRangeDto);

	/**
	 * <p>
	 * To update the list of lab test result range.
	 * </p>
	 *
	 * @param labTestResultRangeRequestDto entity
	 * @return List of updated LabTestResultRange
	 */
	public List<LabTestResultRange> updateLabTestResultRanges(
		LabTestResultRangeRequestDTO labTestResultRangeRequestDto);

	/**
	 * <p>
	 * To remove the list of lab test result range by it's id.
	 * </p>
	 *
	 * @param id - lab test result id
	 * @param tenantI - tenant id
	 * @return boolean - removal status
	 */
	public boolean removeLabTestResultRange(long id, Long tenantId);

	/**
	 * <p>
	 * To list the lab test result range by lab test result id.
	 * </p>
	 *
	 * @param labTestResultId - lab test result id
	 * @return List of LabTestResultRangeDTO
	 */
	public List<LabTestResultRange> getLabTestResultRange(long labTestResultId);

	/**
	 * <p>
	 * To list the lab test result range by lab test result ids.
	 * </p>
	 *
	 * @param labTestResultId - lab test result ids
	 * @return Map of LabTestResultRangeDTO
	 */
	public Map<Long, List<LabTestResultRangeDTO>> getLabTestResultRange(List<Long> labTestResultIds);

}
