
package com.invoicereview.invoice_review_backend.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;

public record InvoiceFieldCorrectionResponse(
        UUID id,
        UUID lineItemId,
        String fieldName,
        String oldValue,
        String newValue,
        OffsetDateTime correctedAt
) {
}
