package com.mdtlabs.coreplatform.spiceservice.staticdata.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.json.JSONArray;
import org.json.JSONObject;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.common.contexts.UserTenantsContextHolder;
import com.mdtlabs.coreplatform.common.exception.Validation;
import com.mdtlabs.coreplatform.common.logger.Logger;
import com.mdtlabs.coreplatform.common.model.dto.RoleDTO;
import com.mdtlabs.coreplatform.common.model.dto.UserDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CustomizationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.MedicalReviewStaticDataDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.MetaFormDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SiteResponseDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.StaticDataDTO;
import com.mdtlabs.coreplatform.common.model.entity.Account;
import com.mdtlabs.coreplatform.common.model.entity.BaseEntity;
import com.mdtlabs.coreplatform.common.model.entity.Site;
import com.mdtlabs.coreplatform.common.model.entity.spice.AccountCustomization;
import com.mdtlabs.coreplatform.common.model.entity.spice.AccountWorkflow;
import com.mdtlabs.coreplatform.common.model.entity.spice.Comorbidity;
import com.mdtlabs.coreplatform.common.model.entity.spice.Complaints;
import com.mdtlabs.coreplatform.common.model.entity.spice.Complication;
import com.mdtlabs.coreplatform.common.model.entity.spice.CultureValues;
import com.mdtlabs.coreplatform.common.model.entity.spice.CurrentMedication;
import com.mdtlabs.coreplatform.common.model.entity.spice.Diagnosis;
import com.mdtlabs.coreplatform.common.model.entity.spice.DosageForm;
import com.mdtlabs.coreplatform.common.model.entity.spice.FormMetaUi;
import com.mdtlabs.coreplatform.common.model.entity.spice.Frequency;
import com.mdtlabs.coreplatform.common.model.entity.spice.Lifestyle;
import com.mdtlabs.coreplatform.common.model.entity.spice.MedicalCompliance;
import com.mdtlabs.coreplatform.common.model.entity.spice.ModelQuestions;
import com.mdtlabs.coreplatform.common.model.entity.spice.NutritionLifestyle;
import com.mdtlabs.coreplatform.common.model.entity.spice.PhysicalExamination;
import com.mdtlabs.coreplatform.common.model.entity.spice.Reason;
import com.mdtlabs.coreplatform.common.model.entity.spice.RegionCustomization;
import com.mdtlabs.coreplatform.common.model.entity.spice.SideMenu;
import com.mdtlabs.coreplatform.common.model.entity.spice.Symptom;
import com.mdtlabs.coreplatform.common.util.CommonUtil;
import com.mdtlabs.coreplatform.spiceservice.AdminApiInterface;
import com.mdtlabs.coreplatform.spiceservice.common.repository.CultureValuesRepository;
import com.mdtlabs.coreplatform.spiceservice.frequency.service.FrequencyService;
import com.mdtlabs.coreplatform.spiceservice.metadata.repository.UnitRepository;
import com.mdtlabs.coreplatform.spiceservice.metadata.service.ComorbidityService;
import com.mdtlabs.coreplatform.spiceservice.metadata.service.ComplaintsService;
import com.mdtlabs.coreplatform.spiceservice.metadata.service.ComplicationService;
import com.mdtlabs.coreplatform.spiceservice.metadata.service.CultureService;
import com.mdtlabs.coreplatform.spiceservice.metadata.service.CurrentMedicationService;
import com.mdtlabs.coreplatform.spiceservice.metadata.service.DiagnosisService;
import com.mdtlabs.coreplatform.spiceservice.metadata.service.DosageFormService;
import com.mdtlabs.coreplatform.spiceservice.metadata.service.DosageFrequencyService;
import com.mdtlabs.coreplatform.spiceservice.metadata.service.FormMetaService;
import com.mdtlabs.coreplatform.spiceservice.metadata.service.LifestyleService;
import com.mdtlabs.coreplatform.spiceservice.metadata.service.MedicalComplianceService;
import com.mdtlabs.coreplatform.spiceservice.metadata.service.ModelQuestionsService;
import com.mdtlabs.coreplatform.spiceservice.metadata.service.NutritionLifestyleService;
import com.mdtlabs.coreplatform.spiceservice.metadata.service.PhysicalExaminationService;
import com.mdtlabs.coreplatform.spiceservice.metadata.service.ReasonService;
import com.mdtlabs.coreplatform.spiceservice.metadata.service.RiskAlgorithmService;
import com.mdtlabs.coreplatform.spiceservice.metadata.service.SideMenuService;
import com.mdtlabs.coreplatform.spiceservice.staticdata.service.StaticDataService;
import com.mdtlabs.coreplatform.spiceservice.symptom.service.SymptomService;

/**
 * <p>
 * This service implements the static data service and is responsible for
 * implementing business logic needed to get meta data related to the service.
 * </p>
 *
 * @author Niraimathi S created on Jun 30, 2022
 */
@Service
public class StaticDataServiceImpl implements StaticDataService {

	@Autowired
	private AdminApiInterface adminApiInterface;
	
	@Autowired
	private ComorbidityService comorbidityService;
	
	@Autowired
	private ComplaintsService complaintsService;
	
	@Autowired
	private ComplicationService complicationService;
	
	@Autowired
    private CultureService cultureService;
	
	@Autowired
	private CultureValuesRepository cultureValuesRepository;
	
	@Autowired
	private CurrentMedicationService currentMedicationService;
	
	@Autowired
	private DiagnosisService diagnosisService;
	
	@Autowired
	private DosageFormService dosageFormService;
	
	@Autowired
	private DosageFrequencyService dosageFrequencyService;
	
	@Autowired
	private FormMetaService formMetaService;
	
	@Autowired
	private FrequencyService frequencyService;
	
	@Autowired
	private LifestyleService lifestyleService;
	
	@Autowired
	private MedicalComplianceService medicalComplianceService;
	
	private ModelMapper mapper = new ModelMapper();
	
	@Autowired
	private ModelQuestionsService modelQuestionsService;
	
	@Autowired
	private NutritionLifestyleService nutritionLifestyleService;
	
	@Autowired
	private PhysicalExaminationService physicalExaminationService;
	
	@Autowired
	private ReasonService reasonService;
	
	@Autowired
	private RiskAlgorithmService riskAlgorithmService;
	
	@Autowired
	private SideMenuService sideMenuService;
	
	@Autowired
	private SymptomService symptomService;
	
	@Autowired
	private UnitRepository unitRepository;
		
	private Map<Long, Object> jsonCultureMap = new HashMap<>();
	
    private Map<Long, String>  cultureMap = new HashMap<>();

    /**
     * {@inheritDoc}
     */
    public StaticDataDTO getStaticData(Long cultureId) {
        String token = CommonUtil.getAuthToken();
        Long tenantId = UserSelectedTenantContextHolder.get();
        List<Site> sites = adminApiInterface.getSitesByTenantIds(token, tenantId, UserTenantsContextHolder.get());
        Account account = adminApiInterface.getAccountById(token, tenantId, sites.get(0).getAccountId());
//        List<Long> customizedWorkflows = account.getCustomizedWorkflows().stream().map(BaseEntity::getId).toList();
        Map<String, Boolean> clinicalWorkflowResponse = new HashMap<>();
        for (AccountWorkflow accountWorkflow : account.getClinicalWorkflows()) {
            clinicalWorkflowResponse.put(accountWorkflow.getWorkflow(), true);
        }
        StaticDataDTO response = new StaticDataDTO();
        // if (!Objects.isNull(customizedWorkflows) && !customizedWorkflows.isEmpty()) {
        // 	response.setCustomizedWorkflow(new HashMap<>());
        // }
        UserDTO userDto = UserContextHolder.getUserDto();
        List<String> userRoles = userDto.getRoles().stream().map(RoleDTO::getName).toList();
        List<AccountWorkflow> workflows = adminApiInterface.getAllAccountWorkFlows(token, tenantId);
		List<String> unselectedWorkflowNames = new ArrayList<>();
		for (AccountWorkflow workflow : workflows) {
            if (!clinicalWorkflowResponse.keySet().contains(workflow.getWorkflow())) {
                unselectedWorkflowNames.add(workflow.getWorkflow());
            }
        }
        List<Long> siteIds = sites.stream().map(Site::getId).toList();
        response.setPrograms(adminApiInterface.getPrograms(token, tenantId, siteIds));
        response.setClinicalWorkflow(clinicalWorkflowResponse);
        response.setAccountId(account.getId());
        response.setOperatingUnitId(sites.get(0).getOperatingUnit().getId());
        response.setSites(constructSiteAndUserRole(sites, userDto, userRoles));
        Site defaultSite = getDefaultSite(tenantId, sites);
		response.setDefaultSite(defaultSite);
		response.setCultures(cultureService.getAllCultures());
		response.setOperatingSites(
            adminApiInterface.getSitesByOperatingUnitId(token, tenantId, sites.get(0).getOperatingUnit().getId()));
        cultureId = (Objects.isNull(cultureId) || Constants.ZERO == cultureId) ? 
                cultureService.getCultureByName(Constants.DEFAULT_CULTURE_VALUE).getId() : cultureId;
        setMetaData(response, userDto.getCountry().getId(), token, tenantId, userRoles,
               cultureId);
        getAccountCustomization(defaultSite, response, token, tenantId, unselectedWorkflowNames, account.getCustomizedWorkflows(), cultureId);
        return response;
    }

	/**
	 * <p>
	 * Find the default site from list of site using tenant id.
	 * </p>
	 *
	 * @param tenantId - tenant ID
	 * @param sites - sites
	 * @return Site Entity
	 */
	private Site getDefaultSite(Long tenantId, List<Site> sites) {
	    for (Site site  : sites) {
		    if (tenantId.equals(site.getTenantId())) {
				return site;
			}
		}
		return null;
	}
	
	/**
	 * <p>
	 * This method construct site user role name.
	 * </p>
	 *
	 * @param sites - site list
	 * @param userDto - userDTO containing user details
	 * @param userRoles - user roles
	 * @return List of SiteDTO
	 */
	private List<SiteResponseDTO> constructSiteAndUserRole(List<Site> sites, UserDTO userDto, List<String> userRoles) {
        List<String> roleDisplayNames = userDto.getRoles().stream().map(role -> Constants.ROLES.get(role.getName())).collect(Collectors.toList());
        mapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
        List<SiteResponseDTO> siteDtoList = mapper.map(sites, new TypeToken<List<SiteResponseDTO>>() {}.getType());
        siteDtoList.stream().forEach(siteDto -> {
        	siteDto.setRoleName(userRoles);
            siteDto.setDisplayName(roleDisplayNames);
        });
        return siteDtoList;
    }

    /**
     * <p>
     * Sets meta data like DosageForms, Units, etc.,
     * </p>
     *
     * @param response  Object containing meta data.
     * @param countryId user country id
     */
    private void setMetaData(StaticDataDTO response, long countryId, String token, long tenantId, List<String> userRoles, long cultureId) {
        Map<String, Map<Long, String>> cultureValuesMap;
        Map<String, Map<Long, Object>> jsonCultureValuesMap;
        if(Constants.CULTURE_VALUES_MAP.isEmpty()) {
            getCultureValues(cultureId);
        } 
        cultureValuesMap = Constants.CULTURE_VALUES_MAP;
        jsonCultureValuesMap = Constants.JSON_CULTURE_VALUES_MAP;
        
        List<SideMenu> sideMenus = sideMenuService.getSideMenus(userRoles);
        jsonCultureMap = jsonCultureValuesMap.get(Constants.CULTURE_VALUE_SIDE_MENU);
        sideMenus.stream().forEach(sideMenu -> sideMenu.setCultureValues(jsonCultureMap.get(sideMenu.getId())));;
        response.setMenus(sideMenus);
        
        cultureMap = cultureValuesMap.get(Constants.DOSAGE_FORM);
        List<DosageForm> dosageForms = dosageFormService.getDosageFormNotOther();
        dosageForms.stream().forEach(form -> form.setCultureValue(cultureMap.get(form.getId())));
        response.setDosageForm(dosageForms);
        
        response.setUnits(unitRepository.findByNameNotLike(Constants.OTHER));
    
        cultureMap = cultureValuesMap.get(Constants.NUTRITION_LIFESTYLE);
        Set<NutritionLifestyle> nutritionLifestyles = nutritionLifestyleService
                .getNutritionLifestyleByIds(cultureMap.keySet());
        nutritionLifestyles.stream().forEach(lifestyle -> lifestyle.setCultureValue(cultureMap.get(lifestyle.getId())));
        response.setNutritionLifestyle(nutritionLifestyles.stream().toList());

        cultureMap = cultureValuesMap.get(Constants.CULTURE_VALUE_SYMPTOMS);
        List<Symptom> symptoms = symptomService.getSymptoms();
        symptoms.stream().forEach(symptom -> symptom.setCultureValue(cultureMap.get(symptom.getId())));
        response.setSymptoms(symptoms);
        
        cultureMap = cultureValuesMap.get(Constants.CULTURE_VALUE_MEDICAL_COMPLIANCES);
        List<MedicalCompliance> medicalCompliances = medicalComplianceService.getMedicalCompliances();
        medicalCompliances.stream().forEach(compliance -> compliance.setCultureValue(cultureMap.get(compliance.getId())));
        response.setMedicalCompliances(medicalCompliances);
        
        cultureMap = cultureValuesMap.get(Constants.CULTURE_VALUE_DIAGNOSIS);
        List<Diagnosis> diagnosisList = diagnosisService.getDiagnosis();
        diagnosisList.stream().forEach(diagnosis -> diagnosis.setCultureValue(cultureMap.get(diagnosis.getId())));
        response.setDiagnosis(diagnosisList);
        
        cultureMap = cultureValuesMap.get(Constants.CULTURE_VALUE_REASONS);
        List<Reason> reasons = reasonService.getReasons();
        reasons.stream().forEach(reason -> reason.setCultureValue(cultureMap.get(reason.getId())));
        response.setReasons(reasons);

        response.setCvdRiskAlgorithms(riskAlgorithmService.getRiskAlogorithms(countryId).getRiskAlgorithm());
     
        response.setCountries(List.of(adminApiInterface.getCountryById(token, tenantId, countryId)));
        response.setCounties(adminApiInterface.getAllCountyByCountryId(token, tenantId, countryId));
        response.setSubcounties(adminApiInterface.getAllSubCountyByCountryId(token, tenantId, countryId));
        response.setMentalHealth(getMentalHealthStaticData(countryId, cultureId));
        response.setDosageFrequency(
            dosageFrequencyService.getDosageFrequency(Sort.by(Sort.Direction.ASC, Constants.DISPLAY_ORDER)));
    }

    /**
     * <p>
     * To get account or region based workflow.
     * </p>
     *
     * @param countryId user country ID
     * @param response  object containing meta data.
     * @return List - list of account customization entity
     */
    private List<AccountCustomization> getAccountCustomization(Site defaultSite, StaticDataDTO response, String token,
        long tenantId, List<String> unselectedWorkflowNames, List<AccountWorkflow> customizdWorkflows, long cultureId) {
            // Map<Long, List<String>> flows = customizdWorkflows.stream().map(obj -> obj).collect(Collectors.toMap(BaseEntity::getId, AccountCustomization::getViewScreens))
            List<String> screenTypes = new ArrayList<>(Arrays.asList(Constants.WORKFLOW_ENROLLMENT,
                    Constants.WORKFLOW_SCREENING, Constants.WORKFLOW_ASSESSMENT, Constants.MODULE));
            List<String> category = List.of(Constants.INPUT_FORM, Constants.CONSENT_FORM);
            List<AccountCustomization> accountCustomizations = adminApiInterface.getAccountCustomization(token, tenantId,
                    Map.of(Constants.SCREEN_TYPES, screenTypes, Constants.CATEGORY, category, Constants.COUNTRY_ID, defaultSite.getCountryId()));

            List<AccountCustomization> accountConsentForms = new ArrayList<>();
            List<Map<String, Object>> customizedModules = new ArrayList<>();
            if (null != accountCustomizations && !accountCustomizations.isEmpty()) {
                accountConsentForms = accountCustomizations.stream().filter(
                        customization -> !Objects.isNull(customization.getAccountId()) &&
                                customization.getAccountId().equals(defaultSite.getAccountId()) &&
                                customization.getCategory().equals("Consent_form")
                ).toList();
                for (AccountCustomization form : accountCustomizations) {
                    if (form.getType().equals(Constants.MODULE) && customizdWorkflows.stream().map(BaseEntity::getId).toList().contains(form.getClinicalWorkflowId())) {
                        Map<String, Object> customForm = new HashMap<>();
                        customForm.put(Constants.VIEW_SCREENS, customizdWorkflows.stream().filter(flow -> flow.getId().equals(form.getClinicalWorkflowId())).findAny().get().getViewScreens());
                        customForm.put(Constants.FORM_INPUT, form.getFormInput());
                        customForm.put(Constants.ID, form.getClinicalWorkflowId());
                        customizedModules.add(customForm);
                    }
                }
                // customizedModules = accountCustomizations.stream()
                //         .filter(form -> (form.getType().equals(Constants.MODULE)) && customizdWorkflows.contains(form.getClinicalWorkflowId())).toList();
            }
            response.setCustomizedWorkflow(customizedModules);
            List<String> regionCustomizationTypes = new ArrayList<>(screenTypes);
            List<String> regionConsentFormTypes = screenTypes;
            Map<String, Object> requestData = Map.of(Constants.REGION_CUSTOMIZATION_TYPES, regionCustomizationTypes,
                    Constants.REGION_CONSENT_FORM_TYPES, category);

            if (!regionConsentFormTypes.isEmpty()) {
                constructRegionCustomization(token, tenantId, unselectedWorkflowNames, requestData, response, accountConsentForms, cultureId);
            }
            return accountCustomizations;
    }

	/**
	 * <p>
	 * Construct regional customization based on inputs.
	 * </p>
	 *
	 * @param token - Authorization token
	 * @param tenantId - user tenant ID
	 * @param unselectedWorkflowNames - unselected workflow names
	 * @param requestData - Request Data
	 * @param response - static data response
	 */
	private void constructRegionCustomization(String token, long tenantId, List<String> unselectedWorkflowNames,
		Map<String, Object> requestData, StaticDataDTO response, List<AccountCustomization> accountConsentForms, long cultureId) {
        List<RegionCustomization> regionCustomizations = adminApiInterface.getRegionCustomizations(token, tenantId, cultureId);
        Map<String, String> accountConsentFormTypes = new HashMap<>();
        if (!accountConsentForms.isEmpty()) {
            accountConsentForms.stream().forEach( consentForms ->
                accountConsentFormTypes.put(consentForms.getType(), consentForms.getFormInput())
            );
            accountConsentForms.stream().map(data -> {
                return new CustomizationDTO(data.getType(), data.getCategory(), data.getFormInput(),
                        data.getCountryId(), data.getTenantId());
            });
        }
		Map<String, String> assessment = new HashMap<>();
		Map<String, String> enrollment = new HashMap<>();
		Map<String, String> screening = new HashMap<>();
		if (!Objects.isNull(regionCustomizations) && !regionCustomizations.isEmpty()) {
		    for (RegionCustomization customization : regionCustomizations) {
		        if (!unselectedWorkflowNames.isEmpty()
	                && customization.getCategory().equals(Constants.INPUT_FORM)) {
		            try {
		                JSONObject json = new JSONObject(customization.getFormInput().toString());
		                JSONArray formLayoutArray = json.optJSONArray(Constants.FORM_LAYOUT);
		                JSONArray updatedFormLayoutArray = new JSONArray();
		                for (int i = 0; i < formLayoutArray.length(); i++) {        // List<Map<String,>>

		                    JSONObject explrObject = formLayoutArray.getJSONObject(i);
                            if (!(unselectedWorkflowNames.contains(explrObject.optString(Constants.ID, Constants.EMPTY))
                                || unselectedWorkflowNames
                                .contains(explrObject.optString(Constants.FAMILY, Constants.EMPTY)))) {
                                updatedFormLayoutArray.put(explrObject);
		                    }
		                }
		                json.put(Constants.FORM_LAYOUT, updatedFormLayoutArray);
		                customization.setFormInput(json.toString());
		            } catch (Exception e) {
		            	Logger.logError(" Error while contruct JSON object : " + e.getMessage());
		            	throw new Validation(1001);
		            }
		        } else if (accountConsentFormTypes.keySet().contains(customization.getType()))  {
                    customization.setFormInput(
                            accountConsentFormTypes.get(customization.getType())
                    );
                }
		        setScreening(assessment, enrollment, screening, customization);
		    }
		}
		response.setEnrollment(enrollment);
        response.setAssessment(assessment);
        response.setScreening(screening);
	}

    /**
     * <p>
     * Updates form layout based on json object.
     * </p>
     *
     * @param unselectedWorkflowNames - list of names
     * @param json - json object
     * @return JSONArray - json array
     */
    private JSONArray updateFormLayout(List<String> unselectedWorkflowNames, JSONObject json) {
        JSONArray formLayoutArray = json.optJSONArray(Constants.FORM_LAYOUT);
        JSONArray updatedFormLayoutArray = new JSONArray();
        for (int i = 0; i < formLayoutArray.length(); i++) {
            JSONObject explrObject = formLayoutArray.getJSONObject(i);
            if (!(unselectedWorkflowNames.contains(explrObject.optString(Constants.ID, Constants.EMPTY))
                || unselectedWorkflowNames
                .contains(explrObject.optString(Constants.FAMILY, Constants.EMPTY)))) {
                updatedFormLayoutArray.put(explrObject);
            }
        }
        return updatedFormLayoutArray;
    }

    /**
     * <p>
     * Sets screening map based on cusotmization.
     * </p>
     *
     * @param assessment - assessment map
     * @param enrollment - enrollment map
     * @param screening - screening map
     * @param customization - entity
     */
    private void setScreening(Map<String, String> assessment, Map<String, String> enrollment,
            Map<String, String> screening, RegionCustomization customization) {
        if (customization.getType().equalsIgnoreCase(Constants.SCREENING)) {
            screening.put(customization.getCategory(), customization.getFormInput());
        }
        if (customization.getType().equalsIgnoreCase(Constants.ENROLLMENT)) {
            enrollment.put(customization.getCategory(), customization.getFormInput());
        }
        if (customization.getType().equalsIgnoreCase(Constants.ASSESSMENT)) {
            assessment.put(customization.getCategory(), customization.getFormInput());
        }
    }

    /**
     * <p>
     * Gets mental health meta data for a particular country.
     * </p>
     *
     * @param countryId country ID of the user.
     * @return Collection on mental health meta data.
     */
    public List<Map<String, String>> getMentalHealthStaticData(Long countryId, Long cultureId) {
        Map<String, Map<Long, String>> cultureValuesMap = new HashMap<>();
        if(Constants.CULTURE_VALUES_MAP.isEmpty()) {
            getCultureValues(cultureId);
        } 
        cultureValuesMap = Constants.CULTURE_VALUES_MAP;
        cultureMap = cultureValuesMap.get(Constants.CULTURE_VALUE_MODEL_QUESTIONS);
        List<ModelQuestions> modelQuestions = modelQuestionsService.getModelQuestions(countryId);
        if (Objects.isNull(modelQuestions) || modelQuestions.isEmpty()) {
            modelQuestions = modelQuestionsService.getModelQuestionsByIsDefault();
        }
        modelQuestions.stream().forEach(question -> question.setCultureValue(cultureMap.get(question.getId())));
        Map<String, List<ModelQuestions>> questions = new HashMap<>();
        for (ModelQuestions question : modelQuestions) {
            if (!questions.keySet().contains(question.getType())) {
                questions.put(question.getType(), new ArrayList<>());
            }
            questions.get(question.getType()).add(question);
        }

        List<Map<String, String>> response = new ArrayList<>();
        ObjectMapper objectMapper = new ObjectMapper();
        for (List<ModelQuestions> question : questions.values()) {
            try {
                response.add(Map.of(Constants.TYPE, question.get(Constants.ZERO).getType(), Constants.QUESTIONS,
            		objectMapper.writeValueAsString(question)));
            } catch (JsonProcessingException e) {
            	Logger.logError(" Error while contruct JSON object : " + e.getMessage());
                throw new Validation(1001);
            }
        }
        return response;
    }

    /**
     * {@inheritDoc}
     */
    public MedicalReviewStaticDataDTO getMedicalReviewStaticData(Long cultureId) {
        MedicalReviewStaticDataDTO response = new MedicalReviewStaticDataDTO();
        Map<String, Map<Long, String>> cultureValuesMap = new HashMap<>();
        Map<String, Map<Long, Object>> jsonCultureValuesMap = new HashMap<>();
        cultureId = (Objects.isNull(cultureId) || Constants.ZERO == cultureId) ? cultureService.getCultureByName(Constants.DEFAULT_CULTURE_VALUE).getId() : cultureId;
        if(Constants.CULTURE_VALUES_MAP.isEmpty() || Constants.JSON_CULTURE_VALUES_MAP.isEmpty()) {
            getCultureValues(cultureId);
        } 
        cultureValuesMap = Constants.CULTURE_VALUES_MAP;
        jsonCultureValuesMap = Constants.JSON_CULTURE_VALUES_MAP;
        
        cultureMap = cultureValuesMap.get(Constants.CULTURE_VALUE_COMORBIDITIES);
        List<Comorbidity> comorbidities = comorbidityService.getComorbidities();
        comorbidities.stream().forEach(comorbidity -> comorbidity.setCultureValue(cultureMap.get(comorbidity.getId())));
        response.setComorbidity(comorbidities);        
        
        cultureMap = cultureValuesMap.get(Constants.CULTURE_VALUE_COMPLIANTS);   
        List<Complaints> compliants = complaintsService.getCompliants();
        compliants.stream().forEach(compliant -> compliant.setCultureValue(cultureMap.get(compliant.getId())));
        response.setComplaints(compliants);
        
        cultureMap = cultureValuesMap.get(Constants.CULTURE_VALUE_CURRENT_MEDICATION);
        List<CurrentMedication> currentMedications = currentMedicationService
                .getCurrentMedicationByIds(cultureMap.keySet());
        currentMedications.stream().forEach(medication -> medication.setCultureValue(cultureMap.get(medication.getId())));
        response.setCurrentMedication(currentMedications);
        
        cultureMap = cultureValuesMap.get(Constants.CULTURE_VALUE_COMPLICATIONS);
        List<Complication> complications = complicationService.getComplications();
        complications.stream().forEach(complication -> complication.setCultureValue(cultureMap.get(complication.getId())));
        response.setComplications(complications);
        
        cultureMap = cultureValuesMap.get(Constants.CULTURE_VALUE_PHYSICAL_EXAMINATION);
        List<PhysicalExamination> physicalExaminations = physicalExaminationService.getPhysicalExamination();
        physicalExaminations.stream().forEach(physicalExam -> physicalExam.setCultureValue(cultureMap.get(physicalExam.getId())));
        response.setPhysicalExamination(physicalExaminations);
        
        cultureMap = cultureValuesMap.get(Constants.CULTURE_VALUE_LIFESTYLE_QUESTIONS);
        List<Lifestyle> lifestyles = lifestyleService.getLifestyles();
        lifestyles.stream().forEach(lifestyle -> lifestyle.setCultureValue(cultureMap.get(lifestyle.getId())));
        
        jsonCultureMap = jsonCultureValuesMap.get(Constants.CULTURE_VALUE_LIFESTYLE_ANSWERS);
        lifestyles.stream().forEach(lifestyle -> lifestyle.setCultureValueAnswers((jsonCultureMap.get(lifestyle.getId())))); 
        response.setLifestyle(lifestyles);
        
        cultureMap = cultureValuesMap.get(Constants.CULTURE_VALUE_FREQUENCY);
        List<Frequency> frequencies = frequencyService.getFrequencies();
        frequencies.stream().forEach(frequency -> frequency.setCultureValue(cultureMap.get(frequency.getId())));
        
        List<Map<String, String>> forms = Constants.FREQUENCIES.values().stream()
            .map(frequency -> Map.of(Constants.LABLE_NAME, frequency.get(Constants.LABEL.toUpperCase()),
            Constants.FREQ_KEY, frequency.get(Constants.FREQ_KEY.toUpperCase()))).toList();
        
        List<String> options = frequencies.stream().filter(frequency -> frequency.getType().equals(Constants.DEFAULT))
            .map(Frequency::getCultureValue).toList();
        response.setTreatmentPlanFormData(Map.of(Constants.FORMS, forms, Constants.OPTIONS, options));
        return response;
    }

    /**
     * {@inheritDoc}
     */
    public MetaFormDTO getMetaFormData(String form) {
        FormMetaUi obj = formMetaService.getMetaForms(form);
        if (null == obj) {
            return null;
        }
        return new MetaFormDTO(obj.getId(), obj.getFormName(),
        		obj.getComponents());
    }
    
    /**
     * <p>
     * To set culture values in constants.
     * </p>
     * 
     * @param cultureId
     */
    private void getCultureValues(long cultureId){         
        List<CultureValues> cultureValues = cultureValuesRepository.findByCultureId(cultureId);
        Map<String, Map<Long, String>> cultureValuesMap = new HashMap<>();
        Map<String, Map<Long, Object>> jsonCultureValuesMap = new HashMap<>();
        cultureValues.forEach(cultureValue -> {
            if (!Objects.isNull(cultureValue.getCultureValue())) {
                if (cultureValuesMap.containsKey(cultureValue.getFormName())) {
                    cultureValuesMap.get(cultureValue.getFormName()).put(cultureValue.getFormDataId(),
                            cultureValue.getCultureValue());
                } else {
                    Map<Long, String> cultureMap = new HashMap<>();
                    cultureMap.put(cultureValue.getFormDataId(), cultureValue.getCultureValue());
                    cultureValuesMap.put(cultureValue.getFormName(), cultureMap);
                }
            } else if (!Objects.isNull(cultureValue.getJsonCultureValue())) {
                if (jsonCultureValuesMap.containsKey(cultureValue.getFormName())) {
                    jsonCultureValuesMap.get(cultureValue.getFormName()).put(cultureValue.getFormDataId(),
                            cultureValue.getJsonCultureValue());
                } else {
                    Map<Long, Object> cultureMap = new HashMap<>();
                    cultureMap.put(cultureValue.getFormDataId(), cultureValue.getJsonCultureValue());
                    jsonCultureValuesMap.put(cultureValue.getFormName(), cultureMap);
                }
            }

        });
        Constants.CULTURE_VALUES_MAP = cultureValuesMap;
        Constants.JSON_CULTURE_VALUES_MAP = jsonCultureValuesMap; 
    }
}
