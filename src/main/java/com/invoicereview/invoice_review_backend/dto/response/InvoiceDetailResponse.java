
package com.invoicereview.invoice_review_backend.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.databind.JsonNode;
import com.invoicereview.invoice_review_backend.enums.DuplicateStatus;
import com.invoicereview.invoice_review_backend.enums.ExtractionStatus;
import com.invoicereview.invoice_review_backend.enums.ReviewStatus;

public record InvoiceDetailResponse(
        UUID id,
        String originalFileName,
        String vendorName,
        String vendorAddress,
        String vendorTaxId,
        String invoiceNumber,
        LocalDate invoiceDate,
        LocalDate dueDate,
        String poNumber,
        String currencyCode,
        BigDecimal subtotal,
        BigDecimal taxTotal,
        BigDecimal totalAmount,
        JsonNode extractedData,
        ExtractionStatus extractionStatus,
        ReviewStatus reviewStatus,
        DuplicateStatus duplicateStatus,
        UUID matchedInvoiceId,
        String extractionError,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        List<InvoiceLineItemResponse> lineItems
) {
}
