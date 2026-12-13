
package com.invoicereview.invoice_review_backend.dto.ai;

import java.math.BigDecimal;

public record GeminiInvoiceLineItemResponse(
        Integer lineNumber,
        String description,
        BigDecimal quantity,
        BigDecimal unitPrice,
        BigDecimal taxRate,
        BigDecimal taxAmount,
        BigDecimal lineTotal
) {
}
