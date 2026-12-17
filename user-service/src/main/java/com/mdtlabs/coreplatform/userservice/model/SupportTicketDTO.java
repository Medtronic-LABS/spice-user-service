package com.mdtlabs.coreplatform.userservice.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * <p>
 * Response of a support request: the reference the health worker can quote to support.
 * </p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SupportTicketDTO {

    private String ticketRef;
}
