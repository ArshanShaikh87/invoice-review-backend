
package com.invoicereview.invoice_review_backend.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;

public record InvoiceReviewResponse(
        UUID id,
        String reviewAction,
        String reviewerLabel,
        String reviewNotes,
        OffsetDateTime reviewedAt
) {
}
