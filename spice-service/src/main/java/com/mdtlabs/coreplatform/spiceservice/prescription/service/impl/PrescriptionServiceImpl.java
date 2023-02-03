package com.mdtlabs.coreplatform.spiceservice.prescription.service.impl;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import javax.validation.Valid;

import org.modelmapper.Conditions;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.PutObjectRequest;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.exception.SpiceValidation;
import com.mdtlabs.coreplatform.common.model.dto.spice.FillPrescriptionRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.FillPrescriptionResponseDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.OtherMedicationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PrescriptionDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PrescriptionHistoryResponse;
import com.mdtlabs.coreplatform.common.model.dto.spice.PrescriptionRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SearchRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientVisit;
import com.mdtlabs.coreplatform.common.model.entity.spice.Prescription;
import com.mdtlabs.coreplatform.common.model.entity.spice.PrescriptionHistory;
import com.mdtlabs.coreplatform.common.util.CommonUtil;
import com.mdtlabs.coreplatform.common.util.DateUtil;
import com.mdtlabs.coreplatform.spiceservice.AdminApiInterface;
import com.mdtlabs.coreplatform.spiceservice.patienttracker.service.PatientTrackerService;
import com.mdtlabs.coreplatform.spiceservice.patienttreatmentplan.service.PatientTreatmentPlanService;
import com.mdtlabs.coreplatform.spiceservice.patientvisit.service.PatientVisitService;
import com.mdtlabs.coreplatform.spiceservice.prescription.repository.PrescriptionHistoryRepository;
import com.mdtlabs.coreplatform.spiceservice.prescription.repository.PrescriptionRepository;
import com.mdtlabs.coreplatform.spiceservice.prescription.service.PrescriptionService;

/**
 * <p>
 * This service class contain all the business logic for prescription module and
 * perform all the user operation here.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
@Service
@Validated
public class PrescriptionServiceImpl implements PrescriptionService {

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    @Autowired
    private PrescriptionHistoryRepository prescriptionHistoryRepository;

    @Autowired
    private PatientVisitService patientVisitService;

    @Autowired
    private AdminApiInterface apiInterface;

    @Autowired
    private AmazonS3 s3Client;

    @Autowired
    private PatientTrackerService patientTrackerService;

    @Autowired
    private PatientTreatmentPlanService patientTreatmentPlanService;

    ModelMapper modelMapper = new ModelMapper();

    @Value("${application.bucket.name}")
    private String bucketName;

    /**
     * {@inheritDoc}
     */
    public List<Prescription> createOrUpdatePrescription(@Valid PrescriptionRequestDTO prescriptionRequestDto) {

        if (Objects.isNull(prescriptionRequestDto)) {
            throw new BadRequestException(1000);
        }

        if (Objects.isNull(prescriptionRequestDto.getSignatureFile())) {
            throw new DataNotAcceptableException(1501);
        }

        if (Objects.isNull(prescriptionRequestDto.getPatientTrackId())
                || Objects.isNull(prescriptionRequestDto.getPatientVisitId())) {
            throw new BadRequestException(1502);
        }

        // String signature = uploadSignature(prescriptionRequestDto.getSignatureFile(),
        // prescriptionRequestDto.getPatientTrackId(),
        // prescriptionRequestDto.getPatientVisitId());

        List<PrescriptionDTO> prescriptionList = prescriptionRequestDto.getPrescriptionList();

        // For other medication, medication id will be -1 in request.
        boolean isOtherPrescriptionPresent = prescriptionList.stream()
                .anyMatch(prescriptionDto -> prescriptionDto.getMedicationId() == -1);

        OtherMedicationDTO otherMedication = isOtherPrescriptionPresent ? getOtherMedication() : null;

        List<Prescription> prescriptionListToCreate = new ArrayList<>();
        List<Prescription> prescriptionListToUpdate = new ArrayList<>();
        Date date = DateUtil.getCurrentDay();
        for (PrescriptionDTO prescriptionDto : prescriptionList) {

            if (!Objects.isNull(prescriptionDto.getIsDeleted()) && prescriptionDto.getIsDeleted()) {
                throw new DataNotAcceptableException(1503);
            }

            if (prescriptionDto.getPrescribedDays() < 0) {
                throw new DataNotAcceptableException(1504);
            }

            Prescription prescription = new Prescription();
            modelMapper.getConfiguration().setPropertyCondition(Conditions.isNotNull())
                    .setFullTypeMatchingRequired(true);
            modelMapper.map(prescriptionRequestDto, prescription);
            modelMapper.map(prescriptionDto, prescription);
            // prescription.setSignature(signature);
            if (prescriptionDto.getMedicationName().equalsIgnoreCase(Constants.OTHER)) {
                prescription.setMedicationId(otherMedication.getId());
                prescription.setBrandName(otherMedication.getBrandName());
                prescription.setClassificationName(otherMedication.getClassificationName());
            }
            prescription
                    .setEndDate(DateUtil.addDate(DateUtil.subtractDates(date, 1), prescriptionDto.getPrescribedDays()));
            if (Objects.isNull(prescriptionDto.getId())) {
                prescription.setId(null);
                prescription.setRemainingPrescriptionDays(
                        !Objects.isNull(prescription.getPrescribedDays()) ? prescription.getPrescribedDays()
                                : Constants.ZERO);
                prescription.setPrescriptionFilledDays(Constants.ZERO);
                prescriptionListToCreate.add(prescription);
            } else if (!Objects.isNull(prescriptionDto.getId()) && ((Objects.isNull(prescriptionDto.getIsDeleted()))
                    || (!Objects.isNull(prescriptionDto.getIsDeleted()) && !prescriptionDto.getIsDeleted()))) {
                prescriptionListToUpdate.add(prescription);
            }
        }

        List<Prescription> prescriptions = new ArrayList<>();

        if (!prescriptionListToCreate.isEmpty()) {
            prescriptions.addAll(addNewPrescriptions(prescriptionListToCreate));
        }

        if (!prescriptionListToUpdate.isEmpty()) {
            prescriptions.addAll(updatePrescriptions(prescriptionListToUpdate));
        }

        updatePrescriptionPatientVisit(prescriptionRequestDto);
        updateMedicationPrescribed(prescriptionRequestDto.getPatientTrackId(), Constants.BOOLEAN_TRUE,
                Constants.BOOLEAN_TRUE);
        return prescriptions;
    }

    /**
     * To get other medication details.
     *
     * @return Other Medication
     */
    public OtherMedicationDTO getOtherMedication() {

        long countryId = UserContextHolder.getUserDto().getCountry().getId();
        OtherMedicationDTO medicationDto = apiInterface
                .getOtherMedication(CommonUtil.getAuthToken(), UserSelectedTenantContextHolder.get(), countryId)
                .getBody();
        return medicationDto;
    }

    /**
     * To add new prescriptions.
     *
     * @param prescriptions - entity
     * @return List of Prescription
     */
    public List<Prescription> addNewPrescriptions(List<Prescription> prescriptions) {
        List<Prescription> addedPrescriptions = prescriptionRepository.saveAll(prescriptions);
        addPrescriptionHistoryData(addedPrescriptions, Constants.BOOLEAN_FALSE);
        return addedPrescriptions;
    }

    /**
     * To update the list of Prescriptions.
     *
     * @param prescriptions - list of prescription entity
     * @return List - list of prescription
     */
    public List<Prescription> updatePrescriptions(List<Prescription> prescriptions) {
        Set<Long> prescriptionIds = prescriptions.stream().map(prescription -> prescription.getId())
                .collect(Collectors.toSet());

        if (prescriptionIds.size() != prescriptions.size()) {
            throw new DataNotAcceptableException(1505);
        }

        List<Prescription> existingPrescriptions = prescriptionRepository.getPrescriptions(prescriptionIds);

        modelMapper.getConfiguration().setPropertyCondition(Conditions.isNotNull()).setFullTypeMatchingRequired(true);

        List<Prescription> existingPrescriptionsToUpdate = new ArrayList<>();

        if (prescriptions.size() != existingPrescriptions.size()) {
            throw new SpiceValidation(1505);
        }

        for (Prescription existingPrescripiton : existingPrescriptions) {
            Prescription prescriptionToUpdate = prescriptions.stream()
                    .filter(prescription -> (prescription.getId() == existingPrescripiton.getId())).findFirst()
                    .orElseThrow(() -> new DataNotAcceptableException(1506));

            if (existingPrescripiton.getPrescribedDays() != prescriptionToUpdate.getPrescribedDays()) {
                prescriptionToUpdate.setPrescriptionFilledDays(Constants.ZERO);
                prescriptionToUpdate.setRemainingPrescriptionDays(prescriptionToUpdate.getPrescribedDays());
            }

            existingPrescriptionsToUpdate.add(prescriptionToUpdate);
        }

        List<Prescription> updatedPrescriptions = prescriptionRepository.saveAll(existingPrescriptionsToUpdate);
        addPrescriptionHistoryData(updatedPrescriptions, Constants.BOOLEAN_FALSE);
        return updatedPrescriptions;
    }

    /**
     * To add the prescription history request.
     *
     * @param prescriptions - list of prescription entity
     * @return List of PrescriptionHistory
     */
    public List<PrescriptionHistory> addPrescriptionHistoryData(List<Prescription> prescriptions,
            boolean addRefillDate) {
        modelMapper.getConfiguration().setPropertyCondition(Conditions.isNotNull()).setFullTypeMatchingRequired(true);
        List<PrescriptionHistory> prescriptionHistories = prescriptions.stream()
                .map(prescription -> modelMapper.map(prescription, PrescriptionHistory.class))
                .collect(Collectors.toList());

        if (addRefillDate) {
            prescriptionHistories.stream().forEach(presc -> {
                presc.setLastRefillDate(new Date());
                presc.setId(null);
            });
        } else {
            prescriptionHistories.stream().forEach(presc -> presc.setId(null));
        }

        return prescriptionHistoryRepository.saveAll(prescriptionHistories);
    }

    /**
     * To update the screening status in the patient visit entity.
     *
     * @param prescriptionRequestDto - entity
     */
    public void updatePrescriptionPatientVisit(PrescriptionRequestDTO prescriptionRequestDto) {
        PatientVisit patientVisit = patientVisitService.getPatientVisit(prescriptionRequestDto.getPatientVisitId(),
                prescriptionRequestDto.getTenantId());
        patientVisit.setPrescription(Constants.BOOLEAN_TRUE);
        patientVisitService.updatePatientVisit(patientVisit);
    }

    /**
     * {@inheritDoc}
     */
    public List<PrescriptionDTO> getPrescriptions(RequestDTO prescriptionListRequestDto) {

        if (Objects.isNull(prescriptionListRequestDto.getPatientTrackId())) {
            throw new DataNotAcceptableException(1256);
        }
        List<Prescription> prescriptions = prescriptionRepository.findByPatientTrackIdAndIsDeleted(
                prescriptionListRequestDto.getPatientTrackId(), prescriptionListRequestDto.getIsDeleted());
        List<PrescriptionDTO> prescriptionsList = new ArrayList<>();
        if (prescriptions.isEmpty()) {
            return prescriptionsList;

        }

        for (Prescription prescription : prescriptions) {
            Date prescribedSince = DateUtil.subtractDates(prescription.getEndDate(),
                    (prescription.getPrescribedDays() - 1));
            int prescriptionRemainingDays = (prescription.getPrescribedDays()
                    - DateUtil.getCalendarDiff(new Date(), prescribedSince, Calendar.DATE));

            PrescriptionDTO prescriptionDto = new PrescriptionDTO();
            modelMapper.getConfiguration().setPropertyCondition(Conditions.isNotNull())
                    .setFullTypeMatchingRequired(Constants.BOOLEAN_TRUE);
            prescriptionDto.setPrescribedSince(prescribedSince);
            prescriptionDto.setPrescriptionRemainingDays(prescriptionRemainingDays);
            modelMapper.map(prescription, prescriptionDto);
            prescriptionsList.add(prescriptionDto);
        }

        return prescriptionsList;
    }

    /**
     * {@inheritDoc}
     */
    public PrescriptionHistoryResponse listPrescriptionHistoryData(RequestDTO prescriptionListRequestDto) {

        PrescriptionHistoryResponse prescriptionHistoryResponse = new PrescriptionHistoryResponse();

        if (Objects.isNull(prescriptionListRequestDto.getPatientTrackId())) {
            throw new DataNotAcceptableException(1256);
        }

        List<Date> patientVisitDates = new ArrayList<>();

        if (prescriptionListRequestDto.isLatestRequired()
                && !Objects.isNull(prescriptionListRequestDto.getPatientVisitId())) {
            List<PatientVisit> patientVisits = patientVisitService.getPatientVisitDates(
                    prescriptionListRequestDto.getPatientTrackId(), null, null, Constants.BOOLEAN_TRUE);
            patientVisitDates = patientVisits.stream().map(patientVisit -> patientVisit.getVisitDate())
                    .collect(Collectors.toList());
            prescriptionListRequestDto.setPatientVisitId(patientVisits.get(patientVisits.size() - 1).getId());
        }

        List<PrescriptionHistory> prescriptionHistories = prescriptionHistoryRepository.getPrescriptionHistory(
                prescriptionListRequestDto.getPrescriptionId(), prescriptionListRequestDto.getPatientVisitId(),
                prescriptionListRequestDto.getPatientTrackId());
        prescriptionHistoryResponse.setPatientPrescription(prescriptionHistories);
        prescriptionHistoryResponse.setPrescriptionHistoryDates(patientVisitDates);
        return prescriptionHistoryResponse;
    }

    /**
     * {@inheritDoc}
     */

    public boolean removePrescription(RequestDTO prescriptionListRequestDto) {
        if (Objects.isNull(prescriptionListRequestDto.getPatientVisitId())) {
            throw new SpiceValidation(1508);
        }
        if (Objects.isNull(prescriptionListRequestDto.getPatientTrackId())) {
            throw new SpiceValidation(1509);
        }
        Prescription prescriptionToBeDeleted = prescriptionRepository.findById(prescriptionListRequestDto.getId())
                .orElseThrow(() -> new DataNotAcceptableException(1506));

        prescriptionToBeDeleted.setDeleted(Constants.BOOLEAN_TRUE);
        prescriptionToBeDeleted.setDiscontinuedOn(new Date());
        prescriptionToBeDeleted.setDiscontinuedReason(prescriptionListRequestDto.getDiscontinuedReason());
        prescriptionToBeDeleted.setTenantId(prescriptionListRequestDto.getTenantId());
        prescriptionRepository.save(prescriptionToBeDeleted);
        updateMedicationPrescribed(prescriptionListRequestDto.getPatientTrackId(), Constants.BOOLEAN_FALSE,
                Constants.BOOLEAN_TRUE);
        return true;
    }

    /**
     * {@inheritDoc}
     */
    public List<FillPrescriptionResponseDTO> getFillPrescriptions(SearchRequestDTO searchRequestDto) {
        if (Objects.isNull(searchRequestDto.getPatientTrackId())) {
            throw new DataNotAcceptableException(1256);
        }

        List<Prescription> prescriptions = prescriptionRepository
                .getRefillPrescriptions(searchRequestDto.getPatientTrackId(), Constants.ZERO, Constants.BOOLEAN_FALSE);
        modelMapper.getConfiguration().setPropertyCondition(Conditions.isNotNull())
                .setFullTypeMatchingRequired(Constants.BOOLEAN_TRUE);
        List<FillPrescriptionResponseDTO> fillPrescriptionResponseDtos = modelMapper.map(prescriptions,
                new TypeToken<List<FillPrescriptionResponseDTO>>() {
                }.getType());

        return fillPrescriptionResponseDtos;
    }

    /**
     * {@inheritDoc}
     */
    public List<Prescription> updateFillPrescription(FillPrescriptionRequestDTO fillPrescriptionRequestDto) {
        if (Objects.isNull(fillPrescriptionRequestDto.getPatientTrackId())
                || Objects.isNull(fillPrescriptionRequestDto.getPatientVisitId())) {
            throw new DataNotAcceptableException(1502);
        }

        if (Objects.isNull(fillPrescriptionRequestDto.getPrescriptions())
                || fillPrescriptionRequestDto.getPrescriptions().isEmpty()) {
            throw new DataNotAcceptableException(1512);

        }

        List<Prescription> prescriptions = fillPrescriptionRequestDto.getPrescriptions();

        List<Long> prescriptionIds = prescriptions.stream().map(prescription -> prescription.getId())
                .collect(Collectors.toList());

        List<Prescription> existingPrescriptions = prescriptionRepository.getActivePrescriptions(prescriptionIds,
                Constants.BOOLEAN_FALSE);

        List<Prescription> prescriptionsToUpdate = new ArrayList<>();

        for (Prescription prescription : prescriptions) {
            Prescription existingPrescription = existingPrescriptions.stream()
                    .filter(existing -> existing.getId() == prescription.getId()).findFirst()
                    .orElseThrow(() -> new DataNotFoundException(1510));

            if (existingPrescription.getRemainingPrescriptionDays() < prescription.getPrescriptionFilledDays()) {
                throw new DataNotAcceptableException(1511);
            }

            int remainingPrescriptionDays = existingPrescription.getRemainingPrescriptionDays()
                    - prescription.getPrescriptionFilledDays();

            existingPrescription.setPrescriptionFilledDays(prescription.getPrescriptionFilledDays());
            existingPrescription.setRemainingPrescriptionDays(remainingPrescriptionDays);
            existingPrescription.setPatientVisitId(fillPrescriptionRequestDto.getPatientVisitId());
            existingPrescription.setTenantId(fillPrescriptionRequestDto.getTenantId());
            existingPrescription.setPatientTrackId(fillPrescriptionRequestDto.getPatientTrackId());
            prescriptionsToUpdate.add(existingPrescription);
        }

        prescriptions = prescriptionRepository.saveAll(prescriptionsToUpdate);

        addPrescriptionHistoryData(prescriptions, Constants.BOOLEAN_TRUE);

        updateMedicationPrescribed(fillPrescriptionRequestDto.getPatientTrackId(), Constants.BOOLEAN_FALSE,
                Constants.BOOLEAN_FALSE);

        return prescriptions;
    }

    /**
     * {@inheritDoc}
     */
    public void updateMedicationPrescribed(Long patientTrackId, boolean isMedicationPrescribed, boolean updateDate) {
        Date nextMedicalReviewDate = null;
        Date lastAssessmentDate = null;
        if (updateDate) {
            nextMedicalReviewDate = patientTreatmentPlanService.getNextFollowUpDate(patientTrackId,
                    Constants.MEDICAL_REVIEW_FREQUENCY);
            lastAssessmentDate = new Date();
        }
        if (!isMedicationPrescribed) {
            if (prescriptionRepository
                    .findByPatientTrackIdAndRemainingPrescriptionDaysGreaterThan(patientTrackId, Constants.ZERO)
                    .isEmpty()) {
                patientTrackerService.updateForFillPrescription(patientTrackId, Constants.BOOLEAN_TRUE,
                        lastAssessmentDate, nextMedicalReviewDate);
            }
        } else {
            patientTrackerService.updateForFillPrescription(patientTrackId, Constants.BOOLEAN_TRUE, lastAssessmentDate,
                    nextMedicalReviewDate);
        }
    }

    /**
     * {@inheritDoc}
     */
    public List<PrescriptionHistory> getRefillPrescriptionHistory(SearchRequestDTO searchRequestDto) {

        List<PrescriptionHistory> prescriptionHistories = new ArrayList<>();

        if (Objects.isNull(searchRequestDto.getPatientTrackId())
                || Objects.isNull(searchRequestDto.getLastRefillVisitId())) {
            throw new DataNotAcceptableException(1502);
        }

        prescriptionHistories = prescriptionHistoryRepository.getFillPrescriptionHistory(
                searchRequestDto.getPatientTrackId(), searchRequestDto.getLastRefillVisitId(), Constants.ZERO);

        return prescriptionHistories;
    }

    /**
     * {@inheritDoc}
     */
    public String uploadSignature(MultipartFile file, Long patientTrackId, Long patientVisitId) {
        File fileObj = convertMultipartFileToFile(file);
        Instant instant = Instant.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(Constants.SIGNATURE_DATE_FORMAT)
                .withZone(ZoneId.of("UTC"));
        String timestamp = formatter.format(instant);
        String fileName = patientTrackId + "_" + patientVisitId + "_" + timestamp + "_prescsign.jpeg";
        s3Client.putObject(new PutObjectRequest(bucketName, fileName, fileObj));
        String url = s3Client.getUrl(bucketName, fileName).toString();
        fileObj.delete();
        return url;
    }

    /**
     * To convert the multipart file to file object.
     *
     * @param file - multi part file
     * @return File - file
     */
    private File convertMultipartFileToFile(MultipartFile file) {
        File convertedFile = new File(file.getOriginalFilename());
        try (FileOutputStream fos = new FileOutputStream(convertedFile)) {
            fos.write(file.getBytes());
        } catch (IOException e) {
            e.printStackTrace();
        }
        return convertedFile;
    }

    /**
     * {@inheritDoc}
     */
    public List<Prescription> findByPatientTrackIdAndPatientVisitIdAndIsDeleted(Long patientTrackId,
            Long patientVisitId, boolean isDeleted) {
        return prescriptionRepository.findByPatientTrackIdAndPatientVisitIdAndIsDeleted(patientTrackId, patientVisitId,
                isDeleted);
    }

    /**
     * {@inheritDoc}
     */
    public int getPrecriptionCount(Date endDate, Long patientTrackId) {
        return prescriptionRepository.getPrecriptionCount(endDate, patientTrackId);
    }

    /**
     * {@inheritDoc}
     */
    public List<PrescriptionHistory> getPrescriptions(Long patientVisitId) {
        return prescriptionHistoryRepository.getPrescriptions(patientVisitId);
    }

}
