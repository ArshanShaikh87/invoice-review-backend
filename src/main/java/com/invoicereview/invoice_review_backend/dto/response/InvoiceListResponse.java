
package com.invoicereview.invoice_review_backend.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

import com.invoicereview.invoice_review_backend.enums.DuplicateStatus;
import com.invoicereview.invoice_review_backend.enums.ExtractionStatus;
import com.invoicereview.invoice_review_backend.enums.ReviewStatus;

public record InvoiceListResponse(
        UUID id,
        String originalFileName,
        String vendorName,
        String invoiceNumber,
        LocalDate invoiceDate,
        LocalDate dueDate,
        String currencyCode,
        BigDecimal totalAmount,
        ExtractionStatus extractionStatus,
        ReviewStatus reviewStatus,
        DuplicateStatus duplicateStatus,
        OffsetDateTime createdAt
) {
}
