
package com.invoicereview.invoice_review_backend.service;

import com.invoicereview.invoice_review_backend.dto.ai.GeminiInvoiceExtractionResponse;

public interface GeminiExtractionService {

    GeminiInvoiceExtractionResponse extractInvoice(
            byte[] fileBytes,
            String mimeType
    );
}
