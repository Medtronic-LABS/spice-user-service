package com.mdtlabs.coreplatform.userservice.model;

import java.util.List;

import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserRequestDTO;

import lombok.Data;

/**
 * Request DTO for calling admin-service POST /shasthya-shebika/kormi-with-shebikas.
 * When {@code shasthyaKormi.id} is set, admin updates that user and creates/updates the listed Shebikas.
 *
 * @author UHIS Team
 */
@Data
public class KormiWithShebikasRequestDTO {

    private UserRequestDTO shasthyaKormi;
    private List<ShasthyaShebikaItemDTO> shasthyaShebikas;
}
