
package com.invoicereview.invoice_review_backend.service;

import com.invoicereview.invoice_review_backend.entity.InvoiceFieldCorrection;
import com.invoicereview.invoice_review_backend.entity.InvoiceReview;

import java.util.List;
import java.util.UUID;

public interface InvoiceReviewService {

    InvoiceReview markAsReviewed(
            UUID invoiceId,
            String reviewerLabel,
            String reviewNotes
    );

    List<InvoiceReview> getReviewHistory(UUID invoiceId);

    List<InvoiceFieldCorrection> getCorrectionHistory(UUID invoiceId);

    InvoiceFieldCorrection recordCorrection(
            UUID invoiceId,
            UUID lineItemId,
            String fieldName,
            String newValue
    );
}
