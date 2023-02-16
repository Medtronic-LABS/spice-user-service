package com.mdtlabs.coreplatform.spiceservice.symptom.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.model.entity.spice.Symptom;
import com.mdtlabs.coreplatform.common.repository.GenericRepository;

/**
 * <p>
 * This is the repository class for communicate link between server side and
 * database. This class used to perform all the user module action in database.
 * In query annotation (nativeQuery = true) the below query perform like SQL.
 * Otherwise its perform like HQL default value for nativeQuery FALSE
 * </p>
 *
 * @author VigneshKumar created on Jun 20, 2022
 */
@Repository
public interface SymptomRepository extends GenericRepository<Symptom> {
	
	public static final String GET_ALL_SYMPTOMS = " select symptoms from Symptom symptoms Order "
		+ "by symptoms.displayOrder DESC";

		public static final String GET_SYMPTOMS_BY_CULTURE = " select symptoms from Symptom symptoms where symptoms.cultureId = :cultureId Order "
		+ "by symptoms.displayOrder ASC";

	/**
	 * <p>
	 * This method is used to get list of symptoms.
	 * </p>
	 *
	 * @return List - list of symptoms entity
	 */
	@Query(value = GET_ALL_SYMPTOMS)
	List<Symptom> getAllSymptoms();

	/**
	 * <p>
	 * This method is used to get list of symptoms by culture.
	 * </p>
	 *
	 * @return List - list of symptoms entity
	 */
	@Query(value = GET_SYMPTOMS_BY_CULTURE)
	List<Symptom> getSymptomsByCulture(Long cultureId);

    public List<Symptom> findByIsDeletedFalseAndIsActiveTrue();

}
