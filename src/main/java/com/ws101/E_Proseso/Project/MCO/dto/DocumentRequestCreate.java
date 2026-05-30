package com.ws101.E_Proseso.Project.MCO.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Payload for {@code POST /api/requests}.
 * Carries data collected across all three wizard steps in request.html.
 *
 * <ul>
 *   <li>Step 1: {@code documentType}, {@code processingFee} from card {@code data-type}/{@code data-fee}</li>
 *   <li>Step 2: personal details from {@code #req-fname} through {@code #req-notes}</li>
 *   <li>Step 3: review only — no new fields collected</li>
 * </ul>
 *
 * @param documentType  the selected document type; must not be blank
 * @param requesterFirstName     requester's given name; must not be blank
 * @param requesterLastName      requester's family name; must not be blank
 * @param address       requester's home address; must not be blank
 * @param purpose       the stated purpose of the request; must not be blank
 * @param notes         optional free-text notes; maps to {@code #req-notes}
 * @param processingFee the fee amount; must be zero or greater
 */
public record DocumentRequestCreate(
        @NotBlank String documentType,
        @NotBlank String requesterFirstName,
        @NotBlank String requesterLastName,
        @NotBlank String address,
        @NotBlank String purpose,
        String notes,
        @NotNull @DecimalMin("0.0") BigDecimal processingFee
) {}
