package com.mdtlabs.coreplatform.userservice.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.Column;
import jakarta.persistence.GenerationType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.Data;
import lombok.EqualsAndHashCode;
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
@EqualsAndHashCode(callSuper = false)
@Table(name = TableConstants.DEACTIVATED_HEALTHFACILITY_USERS)
public class DeactivatedHealthFacilityUser extends BaseEntity {

    @Column(name = FieldConstants.HEALTH_FACILITY_ID)
    private Long healthFacilityId;

    @Column(name = FieldConstants.USERS)
    private Set<Long> users;

    @Column(name = FieldConstants.REPORT_USERS)
    private Set<Long> reportUsers;

    @Column(name = FieldConstants.INSIGHT_USERS)
    private Set<Long> insightUsers;
}
