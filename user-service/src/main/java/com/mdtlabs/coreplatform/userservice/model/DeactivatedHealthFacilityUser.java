package com.mdtlabs.coreplatform.userservice.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.Column;
import jakarta.persistence.GenerationType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.util.Date;
import java.util.Objects;
import java.util.Set;

import com.mdtlabs.coreplatform.commonservice.common.CommonUtil;
import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.FieldConstants;
import com.mdtlabs.coreplatform.commonservice.common.TableConstants;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;

/**
 * <p>
 * This class is an Entity represent DeactivatedHealthFacilityUser fields.
 * </p>
 *
 * @author Dhanalakshmi M created on Apr 18, 2025
 */
@Entity
@Data
@Table(name = TableConstants.DEACTIVATED_HEALTHFACILITY_USERS)
public class DeactivatedHealthFacilityUser {

    @Id
    @Column(name = FieldConstants.ID)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = Constants.HEALTH_FACILITY_ID)
    private Long healthFacilityId;

    private Set<Long> users;

    private Set<Long> reportUsers;

    private Set<Long> insightUsers;

    @Column(name = FieldConstants.CREATED_BY, updatable = false, nullable = true)
    private Long createdBy = getUserValue();

    @Column(name = FieldConstants.UPDATED_BY, nullable = true)
    private Long updatedBy;

    @Column(name = FieldConstants.CREATED_AT, columnDefinition = "TIMESTAMP", nullable = false, updatable = false)
    @CreationTimestamp
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdAt;

    @Column(name = FieldConstants.UPDATED_AT, columnDefinition = "TIMESTAMP")
    @UpdateTimestamp
    @Temporal(TemporalType.TIMESTAMP)
    private Date updatedAt;

    /**
     * This method is used to get user value
     *
     * @return String - user value
     */
    @JsonIgnore
    public long getUserValue() {
        return (!StringUtils.isEmpty(CommonUtil.jobUserName) && Objects.nonNull(createdBy)) ? createdBy :
                Objects.nonNull(UserContextHolder.getUserDto()) ? UserContextHolder.getUserDto().getId() :
                        Constants.ZERO;
    }
}
