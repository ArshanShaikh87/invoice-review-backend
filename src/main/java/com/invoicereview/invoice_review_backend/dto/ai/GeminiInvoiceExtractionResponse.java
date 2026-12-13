
package com.invoicereview.invoice_review_backend.dto.ai;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record GeminiInvoiceExtractionResponse(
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
        List<GeminiInvoiceLineItemResponse> lineItems
) {
}
