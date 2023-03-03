package com.mdtlabs.coreplatform.spiceservice.common.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.model.entity.spice.CultureValues;

@Repository
public interface CultureValuesRepository extends JpaRepository<CultureValues, Long>{

    List<CultureValues> findByCultureId(long cultureId);

}
