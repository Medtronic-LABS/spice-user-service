package com.mdtlabs.coreplatform.spiceservice.patienttreatmentplan.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.modelmapper.Conditions;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.logger.Logger;
import com.mdtlabs.coreplatform.common.model.entity.spice.Frequency;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTracker;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTreatmentPlan;
import com.mdtlabs.coreplatform.common.util.DateUtil;
import com.mdtlabs.coreplatform.spiceservice.frequency.service.FrequencyService;
import com.mdtlabs.coreplatform.spiceservice.patienttreatmentplan.repository.PatientTreatmentPlanRepository;
import com.mdtlabs.coreplatform.spiceservice.patienttreatmentplan.service.PatientTreatmentPlanService;

/**
 * <p>
 * This service class contain all the business logic for patient treatment plan
 * module and perform all the user operation here.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
@Service
public class PatientTreatmentPlanServiceImpl implements PatientTreatmentPlanService {

    @Autowired
    private FrequencyService frequencyService;
    
    private ModelMapper mapper = new ModelMapper();

    @Autowired
    private PatientTreatmentPlanRepository patientTreatmentPlanRepository;

    /**
     * {@inheritDoc}
     */
    public PatientTreatmentPlan getPatientTreatmentPlan(Long patientTrackId) {
        Logger.logDebug("In PatientTreatmentPlanServiceImpl, gets patient treatment plan");
        List<PatientTreatmentPlan> treatmentPlan = patientTreatmentPlanRepository
                .findByPatientTrackIdAndIsDeletedOrderByUpdatedAtDesc(patientTrackId, Constants.BOOLEAN_FALSE);
        return treatmentPlan.isEmpty() ? null : treatmentPlan.get(Constants.ZERO);
    }

    /**
     * {@inheritDoc}
     */
    public PatientTreatmentPlan getPatientTreatmentPlanDetails(Long id) {
        Logger.logDebug("In PatientTreatmentPlanServiceImpl, gets patient treatment plan with id");
        return patientTreatmentPlanRepository.findFirstByPatientTrackIdAndTenantIdAndIsDeletedOrderByUpdatedAtDesc(id,
                UserSelectedTenantContextHolder.get(), Constants.BOOLEAN_FALSE);
    }

    /**
     * {@inheritDoc}
     */
    public PatientTreatmentPlan getPatientTreatmentPlanDetails(Long id, String cvdRiskLevel, Long tenantId) {
        Logger.logDebug("In PatientTreatmentPlanServiceImpl, gets patient treatment plan with tenant id");
        return patientTreatmentPlanRepository.findByPatientTrackIdAndTenantId(id, tenantId);
    }

    /**
     * {@inheritDoc}
     */
    public List<Map<String, String>> createProvisionalTreatmentPlan(PatientTracker patientTracker, String cvdRiskLevel,
            Long tenantId) {
        Logger.logDebug("In PatientTreatmentPlanServiceImpl, create provisional Treatment plan");
        PatientTreatmentPlan treatmentPlan = getPatientTreatmentPlanDetails(patientTracker.getId(), cvdRiskLevel,
                tenantId);
        List<Frequency> frequencyList = frequencyService.getFrequencyListByRiskLevel(cvdRiskLevel);
        List<Map<String, String>> treatmentPlanResponse = new ArrayList<>();
        if (Objects.isNull(treatmentPlan)) {
            treatmentPlan = new PatientTreatmentPlan();
            treatmentPlan.setTenantId(tenantId);
            treatmentPlan.setPatientTrackId(patientTracker.getId());
            treatmentPlan.setRiskLevel(cvdRiskLevel);
            treatmentPlan.setBgCheckFrequency(Constants.BG_PROVISIONAL_FREQUENCY_NAME);
            treatmentPlan.setIsProvisional(Constants.BOOLEAN_TRUE);
            setFrequencies(frequencyList, treatmentPlan);
            treatmentPlan = patientTreatmentPlanRepository.save(treatmentPlan);
            treatmentPlanResponse = updateNextFollowupDetails(treatmentPlan, frequencyList, patientTracker);
        } else {
            treatmentPlanResponse = updateNextFollowupDetailsForExisting(treatmentPlan, patientTracker);
        }
        return treatmentPlanResponse;
    }

    /**
     * <p>
     * This method is used to get next follow-up dates for existing treatment plan.
     * </p>
     *
     * @param treatmentPlan  - entity
     * @param patientTracker - entity
     * @return Treatment plan response
     */
    public List<Map<String, String>> updateNextFollowupDetailsForExisting(PatientTreatmentPlan treatmentPlan,  PatientTracker patientTracker) {
            Logger.logDebug("In PatientTreatmentPlanServiceImpl, updates next follow up details");
            List<Map<String, String>> responseList = new ArrayList<>();
            
            if(null != treatmentPlan.getBpCheckFrequency()) {
                Map<String, String> responseAsMap = new HashMap<>();
                Frequency frequency = frequencyService.getFrequencyByFrequencyNameAndType(treatmentPlan.getBpCheckFrequency(), Constants.DEFAULT);
                patientTracker.setNextBpAssessmentDate(DateUtil.getTreatmentPlanFollowupDate(
                        frequency.getPeriod(),
                        frequency.getDuration()));
                responseAsMap.put(Constants.LABEL, Constants.BP_CHECK_FREQUENCY);
                responseAsMap.put(Constants.VALUE, frequency.getName());
                responseList.add(responseAsMap);
            } else {
                patientTracker.setNextMedicalReviewDate(null);
            }
            if(null != treatmentPlan.getBgCheckFrequency() && !treatmentPlan.getBgCheckFrequency().equals(Constants.BG_PROVISIONAL_FREQUENCY_NAME)) {
                Map<String, String> responseAsMap = new HashMap<>();
                Frequency frequency = frequencyService.getFrequencyByFrequencyNameAndType(treatmentPlan.getBgCheckFrequency(), Constants.DEFAULT);
                patientTracker.setNextBgAssessmentDate(DateUtil.getTreatmentPlanFollowupDate(
                        frequency.getPeriod(),
                        frequency.getDuration()));
                responseAsMap.put(Constants.LABEL, Constants.BG_CHECK_FREQUENCY);
                responseAsMap.put(Constants.VALUE, frequency.getName());
                responseList.add(responseAsMap);
            } else {
                Map<String, String> responseAsMap = new HashMap<>();
                responseAsMap.put(Constants.LABEL, Constants.BG_CHECK_FREQUENCY);
                responseAsMap.put(Constants.VALUE, Constants.BG_PROVISIONAL_FREQUENCY_NAME);
                responseList.add(responseAsMap);
                patientTracker.setNextMedicalReviewDate(null);
            }
            if(null != treatmentPlan.getMedicalReviewFrequency()) {
                Map<String, String> responseAsMap = new HashMap<>();
                Frequency frequency = frequencyService.getFrequencyByFrequencyNameAndType(treatmentPlan.getMedicalReviewFrequency(), Constants.DEFAULT);
                patientTracker.setNextBpAssessmentDate(DateUtil.getTreatmentPlanFollowupDate(
                        frequency.getPeriod(),
                        frequency.getDuration()));
                responseAsMap.put(Constants.LABEL, Constants.MEDICAL_REVIEW_FREQUENCY);
                responseAsMap.put(Constants.VALUE, frequency.getName());
                responseList.add(responseAsMap);
            }            
            return responseList;
        }
    
    /**
     * <p>
     * This method is used to set the frequency values in the treatment plan data.
     * </p>
     *
     * @param frequencyList - list of frequency
     * @param treatmentPlan - entity
     * @return treatmentPlanDurations A Map of treatment plan frequencies for fields
     *         like medical review, bp check etc.,
     */
    private Map<String, String> setFrequencies(List<Frequency> frequencyList, PatientTreatmentPlan treatmentPlan) {
        Map<String, String> treatmentPlanDurations = new HashMap<>();
        if (!frequencyList.isEmpty()) {
            for (Frequency frequency : frequencyList) {
                switch (frequency.getType()) {
                case Constants.FREQUENCY_BP_CHECK:
                    treatmentPlan.setBpCheckFrequency(frequency.getName());
                    treatmentPlanDurations.put(Constants.BP_CHECK_FREQUENCY, frequency.getName());
                    break;
                case Constants.FREQUENCY_BG_CHECK:
                    treatmentPlanDurations.put(Constants.BG_CHECK_FREQUENCY, Constants.BG_PROVISIONAL_FREQUENCY_NAME);
                    break;
                case Constants.FREQUENCY_HBA1C_CHECK:
                    treatmentPlan.setHba1cCheckFrequency(frequency.getName());
                    treatmentPlanDurations.put(Constants.HBA1C_CHECK_FREQUENCY, frequency.getName());
                    break;
                case Constants.FREQUENCY_MEDICAL_REVIEW:
                    treatmentPlan.setMedicalReviewFrequency(frequency.getName());
                    treatmentPlanDurations.put(Constants.MEDICAL_REVIEW_FREQUENCY, frequency.getName());
                    break;
                default:
                    break;
                }
            }
        }
        return treatmentPlanDurations;
    }

    /**
     * <p>
     * This method is used to get next follow-up dates for next treatment plans.
     * </p>
     *
     * @param treatmentPlan  - entity
     * @param frequencyList  - list of frequency
     * @param patientTracker - entity
     * @return Treatment plan response
     */
    public List<Map<String, String>> updateNextFollowupDetails(PatientTreatmentPlan treatmentPlan,
        List<Frequency> frequencyList, PatientTracker patientTracker) {
        Logger.logDebug("In PatientTreatmentPlanServiceImpl, updates next follow up details");
        Map<String, Frequency> frequencyMap = new HashMap<>();
        if (!frequencyList.isEmpty()) {
            frequencyList.stream().forEach(frequency -> frequencyMap.put(frequency.getType(), frequency));
            if (!Objects.isNull(frequencyMap.get(Constants.FREQUENCY_MEDICAL_REVIEW))) {
                patientTracker.setNextMedicalReviewDate(DateUtil.getTreatmentPlanFollowupDate(
                        frequencyMap.get(Constants.FREQUENCY_MEDICAL_REVIEW).getPeriod(),
                        frequencyMap.get(Constants.FREQUENCY_MEDICAL_REVIEW).getDuration()));
            } else {
                patientTracker.setNextMedicalReviewDate(null);
            }
            if (!Objects.isNull(frequencyMap.get(Constants.FREQUENCY_BP_CHECK))) {
                patientTracker.setNextBpAssessmentDate(DateUtil.getTreatmentPlanFollowupDate(
                        frequencyMap.get(Constants.FREQUENCY_BP_CHECK).getPeriod(),
                        frequencyMap.get(Constants.FREQUENCY_BP_CHECK).getDuration()));
            } else {
                patientTracker.setNextMedicalReviewDate(null);
            }
            if (!treatmentPlan.getBgCheckFrequency().equals(Constants.BG_PROVISIONAL_FREQUENCY_NAME)
                    && !Objects.isNull(frequencyMap.get(Constants.BG_PROVISIONAL_FREQUENCY_NAME))) {
                patientTracker.setNextBgAssessmentDate(DateUtil.getTreatmentPlanFollowupDate(
                        frequencyMap.get(Constants.BG_PROVISIONAL_FREQUENCY_NAME).getPeriod(),
                        frequencyMap.get(Constants.BG_PROVISIONAL_FREQUENCY_NAME).getDuration()));
            }
        }
        patientTracker.setLastAssessmentDate(new Date());
        String[] frequencyNames = { Constants.FREQUENCY_MEDICAL_REVIEW, Constants.FREQUENCY_BP_CHECK,
                Constants.FREQUENCY_BG_CHECK };
        return constructTreatmentPlanResponse(frequencyNames, frequencyList);
    }
    
    /**
     * {@inheritDoc}
     */
    public Date getTreatmentPlanFollowupDate(String frequencyName, String frequencyType) {
        Logger.logDebug("In PatientTreatmentPlanServiceImpl, gets treatment plan follow up date");
        Frequency frequency = frequencyService.getFrequencyByFrequencyNameAndType(frequencyName, frequencyType);
        return Objects.isNull(frequency) ? null
                : DateUtil.getTreatmentPlanFollowupDate(frequency.getPeriod(), frequency.getDuration());
    }

    /**
     * <p>
     * Constructs a treatment plan response.
     * </p>
     *
     * @param frequencyLabels - frequency labels
     * @param frequencies     - list of frequency entities
     * @return treatment plan response
     */
    public List<Map<String, String>> constructTreatmentPlanResponse(String[] frequencyLabels,
        List<Frequency> frequencies) {
        Logger.logDebug("In PatientTreatmentPlanServiceImpl, construct patient treatment plan response");
        List<Map<String, String>> responseList = new ArrayList<>();
        if (frequencyLabels.length == frequencies.size()) {
            for (Frequency frequency : frequencies) {
                Map<String, String> responseAsMap = new HashMap<>();
                switch (frequency.getType()) {
                    case Constants.FREQUENCY_MEDICAL_REVIEW:
                        responseAsMap.put(Constants.LABEL, Constants.MEDICAL_REVIEW_FREQUENCY);
                        responseAsMap.put(Constants.VALUE, frequency.getName());
                        responseList.add(responseAsMap);
                        break;
                    case Constants.FREQUENCY_BP_CHECK:
                        responseAsMap.put(Constants.LABEL, Constants.BP_CHECK_FREQUENCY);
                        responseAsMap.put(Constants.VALUE, frequency.getName());
                        responseList.add(responseAsMap);
                        break;
                    case Constants.FREQUENCY_BG_CHECK:
                        responseAsMap.put(Constants.LABEL, Constants.BG_CHECK_FREQUENCY);
                        responseAsMap.put(Constants.VALUE, Constants.BG_PROVISIONAL_FREQUENCY_NAME);
                        responseList.add(responseAsMap);
                        break;
                    default:
                        break;
                }
            }
        }
        return responseList;
    }

    /**
     * {@inheritDoc}
     */
    public boolean updateTreatmentPlanData(PatientTreatmentPlan patientTreatmentPlan) {
        Logger.logDebug("In PatientTreatmentPlanServiceImpl, update patient treatment plan data");
        PatientTreatmentPlan response;
        if (Objects.isNull(patientTreatmentPlan.getId())) {
            response = patientTreatmentPlanRepository.save(patientTreatmentPlan);
        } else {
            PatientTreatmentPlan existPatientTreatmentPlan = patientTreatmentPlanRepository
                    .findByIdAndIsDeleted(patientTreatmentPlan.getId(), Constants.BOOLEAN_FALSE);
            if (Objects.isNull(existPatientTreatmentPlan)) {
                throw new DataNotFoundException(1351);
            }
            existPatientTreatmentPlan.setBgCheckFrequency(patientTreatmentPlan.getBgCheckFrequency());
            existPatientTreatmentPlan.setBpCheckFrequency(patientTreatmentPlan.getBpCheckFrequency());
            existPatientTreatmentPlan.setHba1cCheckFrequency(patientTreatmentPlan.getHba1cCheckFrequency());
            existPatientTreatmentPlan.setMedicalReviewFrequency(patientTreatmentPlan.getMedicalReviewFrequency());
            response = patientTreatmentPlanRepository.save(existPatientTreatmentPlan);
        }

        return !Objects.isNull(response);
    }

    /**
     * <p>
     * To get the next follow up date.
     * </p>
     *
     * @param patientTrackId - patient track id
     * @param freqName       - frequency name
     * @return Date - next follow up date
     */
    public Date getNextFollowUpDate(long patientTrackId, String freqName) {
        Logger.logDebug("In PatientTreatmentPlanServiceImpl, gets next follow up date");
        PatientTreatmentPlan patientTreatmentPlan = getPatientTreatmentPlan(patientTrackId);
        if (!Objects.isNull(patientTreatmentPlan)) {
            String freqType = Constants.DEFAULT;
            if (freqName.equalsIgnoreCase(Constants.FREQUENCY_MEDICAL_REVIEW)) {
                freqName = patientTreatmentPlan.getMedicalReviewFrequency();
            } else if (freqName.equalsIgnoreCase(Constants.FREQUENCY_BP_CHECK)) {
                freqName = patientTreatmentPlan.getBpCheckFrequency();
            } else if (freqName.equalsIgnoreCase(Constants.FREQUENCY_BG_CHECK)) {
                freqName = patientTreatmentPlan.getBgCheckFrequency();
            }
            return getTreatmentPlanFollowupDate(freqName, freqType);
        }
        return null;
    }
}
