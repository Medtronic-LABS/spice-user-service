package com.mdtlabs.coreplatform.spiceservice.common;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.dto.spice.RedRiskDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RiskAlgorithmDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTracker;
import com.mdtlabs.coreplatform.common.model.entity.spice.Symptom;
import com.mdtlabs.coreplatform.spiceservice.symptom.repository.SymptomRepository;

/**
 * <p>
 * This class is for risk algorithm calculation.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
public class RiskAlgorithm {

    private static SymptomRepository symptomRepository;

    public RiskAlgorithm(SymptomRepository symptomRepository) {
        RiskAlgorithm.symptomRepository = symptomRepository;
    }

    /**
     * This method is used to get risk level in assessment.
     *
     * @param riskAlgorithmDto - risk algorithm
     * @return String - risk level
     */
    public static String getRiskLevelInAssessmentDbm(RiskAlgorithmDTO riskAlgorithmDto) {
        String riskLevel = null;
        if (!Objects.isNull(riskAlgorithmDto.getIsPregnant()) && riskAlgorithmDto.getIsPregnant()) {
            // Patient preganancy status is true so patient risk level is high
            riskLevel = Constants.HIGH;

        } else if (!Objects.isNull(riskAlgorithmDto.getRiskLevel())) {
            riskAlgorithmDto.setRiskLevel(calculateRiskLevelFromBpReading(riskAlgorithmDto.getAvgSystolic(),
                    riskAlgorithmDto.getAvgDiastolic(), riskAlgorithmDto.getRiskLevel()));

            riskLevel = calculateRiskFromSymptomAndBpReading(riskAlgorithmDto);
        }
        return riskLevel;
    }

    /**
     * This method is used to calculate risk level form bp reading.
     *
     * @param avgSystolic       - average systolic
     * @param avgDiastolic      - average diastolic
     * @param existingRiskLevel - existing risk level
     * @return String - bp reading
     */
    public static String calculateRiskLevelFromBpReading(Integer avgSystolic, Integer avgDiastolic,
            String existingRiskLevel) {
        // Calculate the patient risk level based on patient BP and existing risk level
        int systolicThreshold = Constants.BP_THRESHOLD_SYSTOLIC;
        int diastolicThreshold = Constants.BP_THRESHOLD_DIASTOLIC;
        String riskLevel = null;
        if (!Objects.isNull(avgSystolic) && !Objects.isNull(avgDiastolic)) {

            if (avgSystolic <= systolicThreshold && avgDiastolic <= diastolicThreshold) {
                riskLevel = Constants.LOW;
            }

            if (((avgSystolic >= 141 && avgSystolic <= 160) || (avgDiastolic >= 91 && avgDiastolic <= 99))
                    && existingRiskLevel == Constants.HIGH) {
                riskLevel = Constants.MODERATE;
            }

            if ((avgSystolic > systolicThreshold && avgSystolic <= 179)
                    || (avgDiastolic > diastolicThreshold && avgDiastolic <= 109
                            && (existingRiskLevel == Constants.MODERATE || existingRiskLevel == Constants.LOW))) {
                riskLevel = Constants.MODERATE;
            }

            if (((avgSystolic >= 161 && avgSystolic <= 179) || (avgDiastolic >= 100 && avgDiastolic <= 109))
                    && existingRiskLevel == Constants.HIGH) {
                riskLevel = Constants.HIGHER_MODERATE;
            }

            if ((avgSystolic >= 180 && avgSystolic <= 199) || (avgDiastolic >= 110 && avgDiastolic <= 119)) {
                riskLevel = Constants.HIGHER_MODERATE;
            }
        } else {
            riskLevel = existingRiskLevel;
        }
        return riskLevel;
    }

    public static String calculateRiskFromSymptomAndBpReading(RiskAlgorithmDTO riskAlgorithmDto) {
        if (!Objects.isNull(riskAlgorithmDto.getSymptoms()) && !riskAlgorithmDto.getSymptoms().isEmpty()) {
            Map<String, Integer> patientSymptomsCount = getPatientSymptomsCategoriesCount(riskAlgorithmDto);
            String symptomRiskLevel = calculateRiskLevelFromSymptoms(patientSymptomsCount, riskAlgorithmDto);
            riskAlgorithmDto.setRiskLevel(symptomRiskLevel);
        }

        if (!Objects.isNull(riskAlgorithmDto.getAvgSystolic()) && !Objects.isNull(riskAlgorithmDto.getAvgSystolic())
                && riskAlgorithmDto.getAvgSystolic() >= 200 || riskAlgorithmDto.getAvgSystolic() >= 120) {
            riskAlgorithmDto.setRiskLevel(Constants.HIGH);
        }
        if (!Objects.isNull(riskAlgorithmDto.getGlucoseValue())) {
            // Calculate the patient risk level using patient glucose values
            riskAlgorithmDto.setRiskLevel(calculateRiskLevelFromGlucoseData(riskAlgorithmDto
                    .getGlucoseValue(),
                    riskAlgorithmDto.getGlucoseType(), riskAlgorithmDto.getRiskLevel()));
        }
        return riskAlgorithmDto.getRiskLevel();

    }

    public static Map<String, Integer> getPatientSymptomsCategoriesCount(RiskAlgorithmDTO riskAlgorithmDTO) {
        Map<String, List<Long>> symptomsCategories = Map.of("category2", new ArrayList<>(), "category3",
                new ArrayList<>(), "category4", new ArrayList<>(), "category5", new ArrayList<>());
        List<Symptom> symptoms = symptomRepository.getAllSymptoms();

        for (Symptom symptom : symptoms) {
            if (!Constants.OTHER.equals(symptom.getName())) {
                if (!Objects.isNull(symptom.getCategories()) && symptom.getCategories().get(Constants.STRING_TWO)) {
                    symptomsCategories.get("category2").add(symptom.getId());
                }
                if (!Objects.isNull(symptom.getCategories()) && symptom.getCategories().get(Constants.STRING_THREE)) {
                    symptomsCategories.get("category3").add(symptom.getId());
                }
                if (!Objects.isNull(symptom.getCategories()) && symptom.getCategories().get(Constants.STRING_FOUR)) {
                    symptomsCategories.get("category4").add(symptom.getId());
                }
                if (!Objects.isNull(symptom.getCategories()) && symptom.getCategories().get(Constants.STRING_FIVE)) {
                    symptomsCategories.get("category5").add(symptom.getId());
                }
            }
        }
        return calculateSymptomsCategoriesCount(riskAlgorithmDTO.getSymptoms(), symptomsCategories);

    }

    public static Map<String, Integer> calculateSymptomsCategoriesCount(Set<Long> patientSymptoms,
            Map<String, List<Long>> symptomsCategories) {
        Map<String, Integer> symptomsCategoriesCount = Map.of("category2count", 0, "category3count", 0,
                "category4count", 0, "category5count", 0);

        for (Long symptomId : patientSymptoms) {
            if (symptomsCategories.get("category2").contains(symptomId)) {
                symptomsCategoriesCount.replace("category2count", symptomsCategoriesCount.get("category2count") + 1);
            }
            if (symptomsCategories.get("category3").contains(symptomId)) {
                symptomsCategoriesCount.replace("category3count", symptomsCategoriesCount.get("category3count") + 1);
            }
            if (symptomsCategories.get("category4").contains(symptomId)) {
                symptomsCategoriesCount.replace("category4count", symptomsCategoriesCount.get("category4count") + 1);
            }
            if (symptomsCategories.get("category5").contains(symptomId)) {
                symptomsCategoriesCount.replace("category5count", symptomsCategoriesCount.get("category5count") + 1);
            }

        }
        return symptomsCategoriesCount;
    }

    public static String calculateRiskLevelFromSymptoms(Map<String, Integer> patientSymptomsCount,
            RiskAlgorithmDTO riskAlgorithmDTO) {
        String symptomRiskLevel = riskAlgorithmDTO.getRiskLevel();
        if (patientSymptomsCount.get("category4count") >= 1) {
            symptomRiskLevel = Constants.HIGHER_MODERATE;
        }
        if (patientSymptomsCount.get("category5count") >= 1 || patientSymptomsCount.get("category2count") >= 1) {
            symptomRiskLevel = Constants.HIGH;
        }
        if ((riskAlgorithmDTO.getAvgSystolic() <= 90 || riskAlgorithmDTO.getAvgDiastolic() <= 60)
                && patientSymptomsCount.get("category3count") >= 1) {
            symptomRiskLevel = Constants.HIGH;
        }
        return symptomRiskLevel;

    }

    /**
     * This method is used to calculate risk level from glucose data.
     *
     * @param glucoseValue      - glucose value
     * @param glucoseType       - glucose type
     * @param existingRiskLevel - existing risk level
     * @return String - risk level
     */
    public static String calculateRiskLevelFromGlucoseData(Float glucoseValue, String glucoseType,
            String existingRiskLevel) {

        if (existingRiskLevel != Constants.HIGH
                && ((glucoseType == Constants.RBS && (glucoseValue >= 13 || glucoseValue < 4))
                        || (glucoseType == Constants.FBS && (glucoseValue > 11 || glucoseValue < 4))
                        || (glucoseType == Constants.RBS && (glucoseValue > 11 || glucoseValue < 4)))) {
            existingRiskLevel = Constants.HIGH;
        }
        if ((glucoseType == Constants.RBS && glucoseValue > 10 && glucoseValue < 12.9)
                || (glucoseType == Constants.FBS && glucoseValue > 7.8 && glucoseValue < 11)
                || (glucoseType == Constants.RBS && glucoseValue > 7.8 && glucoseValue < 11)) {
            switch (existingRiskLevel) {

                case Constants.LOW:
                    existingRiskLevel = Constants.GLUCOSE_MODERATE;
                    break;
                case Constants.MODERATE:
                    existingRiskLevel = Constants.BOTH_MODERATE;
                    break;
                case Constants.HIGHER_MODERATE:
                    existingRiskLevel = Constants.BOTH_HIGHER_MODERATE;
                    break;
            }
        }
        return existingRiskLevel;
    }

    /**
     * Get risk level for new patient based on patient comorbidities, risk factors,
     * diabetes diagnosis and average BP.
     *
     * @param patientTracker PatientTracker object
     * @param redRiskDto     RedRiskDTO object
     * @return riskLevel of the new Patient.
     * @author Niraimathi S
     */
    public static String getRiskLevelForNewPatient(PatientTracker patientTracker, RedRiskDTO redRiskDto) {
        String riskLevel = null;
        if (!Objects.isNull(patientTracker.getIsPregnant())) {
            riskLevel = Constants.HIGH;
        } else if (Constants.ONE <= redRiskDto.getComorbiditiesCount()
                || redRiskDto.getDiabetesDiagControlledType().equals(
                        Constants.DIABETES_UNCONTROLLED_OR_POORLY_CONTROLLED)) {
            riskLevel = Constants.HIGH;
        } else {
            int riskFactorsCount = getRiskFactorsCount(patientTracker);
            riskLevel = calculateRiskFromBpAndRiskFactors(patientTracker, riskFactorsCount, redRiskDto);
        }
        return riskLevel;
    }

    /**
     * Get patient Risk factor count.
     *
     * @param patientTracker PatientTracker object
     * @return riskFactorCount risk factor count
     * @author Niraimathi S
     */
    public static int getRiskFactorsCount(PatientTracker patientTracker) {
        int riskFactorCount = 0;
        if (patientTracker.getGender().equals(Constants.GENDER_MALE)) {
            riskFactorCount++;
        }

        if ((patientTracker.getGender().equals(Constants.GENDER_MALE) && patientTracker.getAge() >= 55)
                || (patientTracker.getGender().equals(Constants.GENDER_FEMALE)
                        && patientTracker.getAge() >= 65)) {
            riskFactorCount++;
        }

        if (patientTracker.isRegularSmoker() == Constants.BOOLEAN_TRUE) {
            riskFactorCount++;
        }

        if (patientTracker.getGlucoseType() == Constants.FBS && patientTracker.getGlucoseValue() >= 5.6
                && patientTracker.getGlucoseValue() <= 6.9) {
            riskFactorCount++;
        }
        if (patientTracker.getBmi() >= 30) {
            riskFactorCount++;
        }
        System.out.println("-------------------------riskFactorCount" + riskFactorCount);
        return riskFactorCount;
    }

    /**
     * Calculate the patient risk level from patient BP level, risk factors count
     * and diabetes diagnosis status.
     *
     * @param patientTracker   PatientTracker object
     * @param riskFactorsCount riskFactor count
     * @param redRiskDto       ResRiskDTO object
     * @return risk level of the patient.
     * @author Niraimathi S
     */
    private static String calculateRiskFromBpAndRiskFactors(PatientTracker patientTracker, int riskFactorsCount,
            RedRiskDTO redRiskDto) {
        String riskLevel = null;
        if (patientTracker.getAvgSystolic() >= 180 || patientTracker.getAvgDiastolic() >= 110) {
            riskLevel = Constants.HIGH;
        } else if ((patientTracker.getAvgSystolic() >= 160 && patientTracker.getAvgSystolic() <= 179)
                || (patientTracker.getAvgDiastolic() >= 100 && patientTracker.getAvgDiastolic() <= 109)) {
            if (riskFactorsCount > 0 || redRiskDto.getDiabetesDiagControlledType() == Constants.DIABETES_WELL_CONTROLLED
                    || redRiskDto.getDiabetesDiagControlledType() == Constants.PRE_DIABETES) {
                riskLevel = Constants.HIGH;
            } else {
                riskLevel = Constants.MODERATE;
            }
        } else if ((patientTracker.getAvgSystolic() >= 140 && patientTracker.getAvgSystolic() <= 159)
                || (patientTracker.getAvgDiastolic() >= 90 && patientTracker.getAvgDiastolic() <= 99)) {
            if (riskFactorsCount >= 3
                    || redRiskDto.getDiabetesDiagControlledType() == Constants.DIABETES_WELL_CONTROLLED) {
                riskLevel = Constants.HIGH;
            } else if ((riskFactorsCount > 0 && riskFactorsCount <= 2)
                    || redRiskDto.getDiabetesDiagControlledType() == Constants.PRE_DIABETES) {
                riskLevel = Constants.MODERATE;
            } else {
                riskLevel = Constants.LOW;
            }
        } else if (patientTracker.getAvgSystolic() <= 139 || patientTracker.getAvgSystolic() <= 89) {
            if (riskFactorsCount >= 3
                    || redRiskDto.getDiabetesDiagControlledType() == Constants.DIABETES_WELL_CONTROLLED) {
                riskLevel = Constants.MODERATE;
            } else {
                riskLevel = Constants.LOW;
            }
        }
        return riskLevel;
    }
}