
package com.invoicereview.invoice_review_backend.dto.request;

import jakarta.validation.constraints.Size;

public record MarkInvoiceReviewedRequest(

        @Size(max = 150, message = "Reviewer name cannot exceed 150 characters")
        String reviewerLabel,

        String reviewNotes

) {
}
