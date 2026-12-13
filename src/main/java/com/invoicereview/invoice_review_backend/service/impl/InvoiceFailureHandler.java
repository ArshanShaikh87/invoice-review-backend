
package com.invoicereview.invoice_review_backend.service.impl;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.invoicereview.invoice_review_backend.enums.ExtractionStatus;
import com.invoicereview.invoice_review_backend.repository.InvoiceRepository;

@Service
public class InvoiceFailureHandler {

    private static final String SAFE_ERROR_MESSAGE =
            "Invoice extraction failed. Please try again or review the invoice manually.";

    private final InvoiceRepository invoiceRepository;

    public InvoiceFailureHandler(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markExtractionFailed(UUID invoiceId, String errorMessage) {

        var invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invoice not found: " + invoiceId));

        invoice.setExtractionStatus(ExtractionStatus.FAILED);
        invoice.setExtractionError(SAFE_ERROR_MESSAGE);

        invoiceRepository.saveAndFlush(invoice);
    }
}
