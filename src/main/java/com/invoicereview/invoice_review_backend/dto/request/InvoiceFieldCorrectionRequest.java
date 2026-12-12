
package com.invoicereview.invoice_review_backend.dto.request;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record InvoiceFieldCorrectionRequest(

        UUID lineItemId,

        @NotBlank(message = "Field name is required")
        @Size(max = 100, message = "Field name cannot exceed 100 characters")
        String fieldName,

        @NotBlank(message = "Corrected value is required")
        String newValue

) {
}
