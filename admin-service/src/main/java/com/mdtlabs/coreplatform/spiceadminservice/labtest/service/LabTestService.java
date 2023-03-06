package com.mdtlabs.coreplatform.spiceadminservice.labtest.service;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.mdtlabs.coreplatform.common.model.dto.spice.LabTestResultDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ResponseListDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.LabTest;

/**
 * <p>
 * This an interface class for lab test module you can implemented this class in
 * any class.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
public interface LabTestService {

    /**
     * <p>
     * This method is used to add a new Labtest.
     * </p>
     *
     * @param labTest - lab test entity
     * @return Labtest Entity
     */
    public LabTest addLabTest(LabTest labTest);

    /**
     * <p>
     * Used to retrieve list of all LabTests in a country.
     * </p>
     *
     * @param requestDto - entity
     * @return List of LabTest entities.
     */
    public ResponseListDTO getAllLabTests(RequestDTO requestDto);

    /**
     * <p>
     * This method is used to search labtests using labtest name.
     * </p>
     *
     * @param requestDto entity
     * @return list of LabTest entities.
     */
    public List<Map> searchLabTests(RequestDTO requestDto);

    /**
     * <p>
     * This method is used to update the status of a labtest which is soft deleted.
     * </p>
     *
     * @param status     - status
     * @param requestDto - entity
     * @return Boolean - true or false
     */
    public boolean removeLabTest(RequestDTO requestDto, boolean status);

    /**
     * <p>
     * This method is used to update a labTest details like name.
     * </p>
     *
     * @param labTest - labtest entity
     * @return labTest Entity
     */
    public LabTest updateLabTest(LabTest labTest);

    /**
     * <p>
     * This method retrieves a single labtest's details.
     * </p>
     *
     * @param requestDto - Request object containing labtest id.
     * @return Medication Entity
     */
    public LabTest getLabTestById(RequestDTO requestDto);

    /**
     * <p>
     * Used to validate labtest details.
     * </p>
     *
     * @param labTest - entity
     * @return boolean - true or false
     */
    public Boolean validateLabTest(LabTest labTest);

    /**
     * <p>
     * This method retrieves a single labtest results details.
     * </p>
     *
     * @param labTestId - lab test id
     * @return List - lab test result list
     */
    public List<LabTestResultDTO> getLabTestResultsById(long labTestId);

    /**
     * <p>
     * Returns LabTest based on name and country id and returns a single labtest.
     * </p>
     *
     * @param searchTerm - search term
     * @param countryId  - country id
     * @return LabTest entity
     */
    public LabTest getLabTestbyName(String searchTerm, long countryId);

    /**
     * <p>
     * Returns List of labtest found using list of labtest IDs.
     * </p>
     *
     * @param uniqueLabTestIds - set of unique lab test ids
     * @return List of LabTest entities
     */
    public List<LabTest> getLabTestsById(Set<Long> uniqueLabTestIds);
}
