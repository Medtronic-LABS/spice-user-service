package com.mdtlabs.coreplatform.spiceservice.patient.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.EnrollmentRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.EnrollmentResponseDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.GetRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.LifestyleDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.MyPatientListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientDetailDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientGetRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientTrackerDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PregnancyRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SearchPatientListDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.Patient;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientPregnancyDetails;
import com.mdtlabs.coreplatform.common.util.spice.EnrollmentInfo;
import com.mdtlabs.coreplatform.spiceservice.message.SuccessCode;
import com.mdtlabs.coreplatform.spiceservice.message.SuccessResponse;
import com.mdtlabs.coreplatform.spiceservice.patient.service.PatientService;
import com.mdtlabs.coreplatform.spiceservice.patienttracker.service.PatientTrackerService;

/**
 * This is the conntroller class for the patient entity. It maintains the
 * request and response for the Patient Entity.
 *
 * @author Niraimathi S
 */
@RestController
@RequestMapping(value = "/patient")
// @Validated
public class PatientController {
        @Autowired
        private PatientService patientService;

        @Autowired
        private PatientTrackerService patientTrackerService;

        private ModelMapper modelMapper = new ModelMapper();

        /**
         * This method is used to add a patient.
         *
         * @param patient - entity
         * @return Patient Entity
         * @author Niraimathi S
         * @throws InterruptedException - exception
         */
        @PostMapping(value = "/enrollment")
        public SuccessResponse<EnrollmentResponseDTO> createPatient(
                        @Validated(EnrollmentInfo.class) @RequestBody EnrollmentRequestDTO patient) {
                return new SuccessResponse<>(SuccessCode.PATIENT_SAVE, patientService.createPatient(patient),
                                HttpStatus.CREATED);
        }

        /**
         * Gets Patient details.
         *
         * @param requestData Request data containing fields like patientTrackId,
         *                    tenantId to get patient details.
         * @return Patient Entity
         * @author Niraimathi S
         */
        @PostMapping(value = "/details")
        public SuccessResponse<PatientTrackerDTO> getPatientDetails(@RequestBody PatientGetRequestDTO requestData) {
                return new SuccessResponse(SuccessCode.GET_PATIENT, patientService.getPatientDetails(requestData),
                                HttpStatus.OK);
        }

        /**
         * Create pregnancy details to the patient.
         *
         * @param requestData Request data containing pregnancy details
         * @return PatientPregnancyDetails Entity.
         * @author Niraimathi S
         */
        @PostMapping(value = "/pregnancy-details/create")
        public SuccessResponse<PregnancyRequestDTO> createPregnancyDetails(
                        @RequestBody PregnancyRequestDTO requestData) {
                PatientPregnancyDetails pregnancyDetails = patientService.createPregnancyDetails(requestData);
                requestData.setId(pregnancyDetails.getId());
                return new SuccessResponse<PregnancyRequestDTO>(SuccessCode.PATIENT_PREGNANCY_SAVE, requestData,
                                HttpStatus.CREATED);
        }

        /**
         * Gets Pregnancy details of a patient.
         *
         * @param requestData Request data with patientTrackId and PatientPregnancy Id
         * @return PatientPregnancyDetails entity.
         * @author Niraimathi S
         */
        @PostMapping(value = "/pregnancy-details")
        public SuccessResponse<PregnancyRequestDTO> getPregnancyDetails(@RequestBody GetRequestDTO requestData) {
                PatientPregnancyDetails pregnancyDetails = patientService.getPregnancyDetails(requestData);
                PregnancyRequestDTO response = null;
                if (!Objects.isNull(pregnancyDetails)) {
                        response = modelMapper.map(pregnancyDetails, PregnancyRequestDTO.class);
                }
                return new SuccessResponse<>(SuccessCode.GET_PATIENT_PREGNANCY, response, HttpStatus.OK);
        }

        /**
         * Updates a patient's pregnancy details.
         *
         * @param requestData Request data containing updated pregnancy details.
         * @return Updated PatientPregnancyDetails Entity.
         * @author Niraimathi S
         */
        @PostMapping(value = "/pregnancy-details/update")
        public SuccessResponse<PatientPregnancyDetails> updatePregnancyDetails(
                        @RequestBody PregnancyRequestDTO requestData) {
                return new SuccessResponse<PatientPregnancyDetails>(SuccessCode.UPDATE_PATIENT_PREGNANCY,
                                patientService.updatePregnancyDetails(requestData), HttpStatus.OK);
        }

        /**
         * This method is used to retrieve patient details with filters like firstname,
         * lastname, medical review date etc.,
         *
         * @param patientRequestDto - entity
         * @return List of patient tracker entity
         * @author Jeyaharini T A
         */
        @PostMapping("/list")
        public SuccessResponse<List<MyPatientListDTO>> getMyPatientsList(
                        @RequestBody PatientRequestDTO patientRequestDto) {

                Map<String, Object> responseMap = patientTrackerService.listMyPatients(patientRequestDto);

                List<MyPatientListDTO> patientListDto = responseMap.containsKey(Constants.PATIENT_LIST)
                                ? (List<MyPatientListDTO>) (responseMap.get(Constants.PATIENT_LIST))
                                : new ArrayList<>();

                Integer totalCount = (responseMap.containsKey(Constants.TOTAL_COUNT)
                                && !Objects.isNull(responseMap.get(Constants.TOTAL_COUNT)))
                                                ? Integer.parseInt(responseMap.get(Constants.TOTAL_COUNT).toString())
                                                : null;

                if (Objects.isNull(totalCount)) {
                        return new SuccessResponse(SuccessCode.SEARCH_PATIENTS, patientListDto, HttpStatus.OK);
                }

                return new SuccessResponse(SuccessCode.SEARCH_PATIENTS, patientListDto, totalCount, HttpStatus.OK);
        }

        /**
         * This method is used to retrieve patient details with filters like firstname,
         * lastname, medical review date etc.,
         *
         * @param patientRequestDto - entity
         * @return List of patient tracker entity
         * @author Jeyaharini T A
         */
        @PostMapping("/search")
        public SuccessResponse<List<SearchPatientListDTO>> searchPatients(
                        @RequestBody PatientRequestDTO patientRequestDto) {
                Map<String, Object> responseMap = patientTrackerService.searchPatients(patientRequestDto);

                List<SearchPatientListDTO> patientListDto = responseMap.containsKey(Constants.PATIENT_LIST)
                                ? (List<SearchPatientListDTO>) responseMap.get(Constants.PATIENT_LIST)
                                : new ArrayList<>();

                Integer totalCount = (responseMap.containsKey(Constants.TOTAL_COUNT)
                                && !Objects.isNull(responseMap.get(Constants.TOTAL_COUNT)))
                                                ? Integer.parseInt(responseMap.get(Constants.TOTAL_COUNT).toString())
                                                : null;

                if (Objects.isNull(totalCount)) {
                        return new SuccessResponse(SuccessCode.SEARCH_PATIENTS, patientListDto, HttpStatus.OK);
                }

                return new SuccessResponse(SuccessCode.SEARCH_PATIENTS, patientListDto, totalCount, HttpStatus.OK);
        }

        /**
         * This method is used to get list of patients in country wise.
         *
         * @param patientRequestDto - entity
         * @return List - list of patient request dto
         */
        @PostMapping("/advance-search/country")
        public SuccessResponse<List<MyPatientListDTO>> getCountryWisePatientsWithAdvanceSearch(
                        @RequestBody PatientRequestDTO patientRequestDto) {
                if (Objects.isNull(patientRequestDto.getOperatingUnitId())) {
                        patientRequestDto.setGlobally(Constants.BOOLEAN_TRUE);
                }
                Map<String, Object> responseMap = patientTrackerService.patientAdvanceSearch(patientRequestDto);
                List<SearchPatientListDTO> patientListDto = (responseMap.containsKey(Constants.PATIENT_LIST)
                                && !Objects.isNull(responseMap.get(Constants.PATIENT_LIST)))
                                                ? (List<SearchPatientListDTO>) responseMap.get(Constants.PATIENT_LIST)
                                                : new ArrayList<>();

                Integer totalCount = (responseMap.containsKey(Constants.TOTAL_COUNT)
                                && !Objects.isNull(responseMap.get(Constants.TOTAL_COUNT)))
                                                ? Integer.parseInt(responseMap.get(Constants.TOTAL_COUNT).toString())
                                                : null;

                if (Objects.isNull(totalCount)) {
                        return new SuccessResponse(SuccessCode.SEARCH_PATIENTS, patientListDto, HttpStatus.OK);
                }

                return new SuccessResponse(SuccessCode.SEARCH_PATIENTS, patientListDto, totalCount, HttpStatus.OK);
        }

        /**
         * This method is used to get list of patient list.
         *
         * @param patientRequestDto - patient request dto
         * @return List - list of patients list dto
         */
        @PostMapping("/advance-search/site")
        public SuccessResponse<List<MyPatientListDTO>> getPatientsWithAdvanceSearch(
                        @RequestBody PatientRequestDTO patientRequestDto) {
                Map<String, Object> responseMap = patientTrackerService.patientAdvanceSearch(patientRequestDto);
                List<SearchPatientListDTO> patientListDto = (responseMap.containsKey(Constants.PATIENT_LIST)
                                && !Objects.isNull(responseMap.get(Constants.PATIENT_LIST)))
                                                ? (List<SearchPatientListDTO>) responseMap.get(Constants.PATIENT_LIST)
                                                : new ArrayList<>();

                Integer totalCount = (responseMap.containsKey(Constants.TOTAL_COUNT)
                                && !Objects.isNull(responseMap.get(Constants.TOTAL_COUNT)))
                                                ? Integer.parseInt(responseMap.get(Constants.TOTAL_COUNT).toString())
                                                : null;

                if (Objects.isNull(totalCount)) {
                        return new SuccessResponse(SuccessCode.SEARCH_PATIENTS, patientListDto, HttpStatus.OK);
                }

                return new SuccessResponse(SuccessCode.SEARCH_PATIENTS, patientListDto, totalCount, HttpStatus.OK);
        }

        /**
         * This method is used to get Patient Basic information
         *
         * @param request -Dto
         * @return PatientDetailsDto
         */
        @PostMapping("/basic-details")
        public SuccessResponse<PatientDetailDTO> getPatientBasicDetails(@RequestBody CommonRequestDTO request) {
                Patient patient = patientService.getPatientBasicDetails(request);
                PatientDetailDTO patientBasicInfo = modelMapper.map(patient, PatientDetailDTO.class);

                return new SuccessResponse<PatientDetailDTO>(SuccessCode.PATIENT_BASIC_DETAILS, patientBasicInfo,
                                HttpStatus.OK);
        }

        /**
         * This method is used to update the patient details
         *
         * @param request - Dto
         * @return PatientDetailsDto
         */
        @PutMapping("/update")
        public SuccessResponse<PatientDetailDTO> updatePatient(@RequestBody PatientDetailDTO request) {
                Patient patient = patientService.updatePatientDetails(request);
                PatientDetailDTO updatedPatient = modelMapper.map(patient, PatientDetailDTO.class);

                return new SuccessResponse<PatientDetailDTO>(SuccessCode.PATIENT_UPDATE, updatedPatient, HttpStatus.OK);
        }

        /**
         * This method is used to get patient lifeStyle details
         *
         * @param request - Dto
         * @return List - list of lifeStyleDto
         */
        @PostMapping("/lifestyle/details")
        public SuccessResponse<List<LifestyleDTO>> getPatientLifeStyleDetails(@RequestBody CommonRequestDTO request) {

                return new SuccessResponse(SuccessCode.PATIENT_LIFESTYLE_DETAILS,
                                patientService.getPatientLifeStyleDetails(request), HttpStatus.OK);
        }

}
