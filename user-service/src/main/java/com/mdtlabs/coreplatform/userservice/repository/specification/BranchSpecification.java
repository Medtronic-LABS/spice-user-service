package com.mdtlabs.coreplatform.userservice.repository.specification;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.Branch;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.District;

import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

/**
 * JPA Specification for dynamic branch filtering in report APIs.
 * Division and country filters are applied via {@link District} (branch has no division_id).
 */
public final class BranchSpecification {

    private BranchSpecification() {
    }

    /**
     * Builds a specification for active, non-deleted branches with optional geo and ID filters.
     */
    public static Specification<Branch> forReport(BranchReportFilterCriteria criteria) {
        return (root, query, cb) -> {
            if (criteria == null) {
                return cb.disjunction();
            }

            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isFalse(root.get("isDeleted")));
            predicates.add(cb.isTrue(root.get("isActive")));

            if (criteria.getBranchIds() != null) {
                if (criteria.getBranchIds().isEmpty()) {
                    return cb.disjunction();
                }
                predicates.add(root.get("id").in(criteria.getBranchIds()));
            }

            if (criteria.getDistrictId() != null) {
                predicates.add(cb.equal(root.get("districtId"), criteria.getDistrictId()));
            }

            if (criteria.getUpazilaId() != null) {
                predicates.add(cb.equal(root.get("chiefdomId"), criteria.getUpazilaId()));
            }

            if (criteria.getCountryId() != null || criteria.getDivisionId() != null) {
                predicates.add(applyDistrictGeoFilter(root, query, cb, criteria));
            }

            if (query != null) {
                query.orderBy(cb.asc(root.get("name")));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static Predicate applyDistrictGeoFilter(
            Root<Branch> branchRoot,
            jakarta.persistence.criteria.CriteriaQuery<?> query,
            jakarta.persistence.criteria.CriteriaBuilder cb,
            BranchReportFilterCriteria criteria) {

        Subquery<Long> districtIdSubquery = query.subquery(Long.class);
        Root<District> districtRoot = districtIdSubquery.from(District.class);
        districtIdSubquery.select(districtRoot.get("id"));

        List<Predicate> districtPredicates = new ArrayList<>();
        districtPredicates.add(cb.isFalse(districtRoot.get("isDeleted")));
        districtPredicates.add(cb.isTrue(districtRoot.get("isActive")));

        if (criteria.getCountryId() != null) {
            districtPredicates.add(cb.equal(districtRoot.get("countryId"), criteria.getCountryId()));
        }
        if (criteria.getDivisionId() != null) {
            districtPredicates.add(cb.equal(districtRoot.get("divisionId"), criteria.getDivisionId()));
        }

        districtIdSubquery.where(districtPredicates.toArray(new Predicate[0]));
        return branchRoot.get("districtId").in(districtIdSubquery);
    }
}
