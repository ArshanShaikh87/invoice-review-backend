
package com.invoicereview.invoice_review_backend.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.invoicereview.invoice_review_backend.entity.Invoice;
import com.invoicereview.invoice_review_backend.enums.ExtractionStatus;
import com.invoicereview.invoice_review_backend.repository.InvoiceRepository;
import org.springframework.boot.persistence.autoconfigure.EntityScan;

@SpringBootTest
@ActiveProfiles("test")
@EntityScan(basePackages = "com.invoicereview.invoice_review_backend.entity")
class InvoiceFailureHandlerIntegrationTests {

    @Autowired
    private InvoiceFailureHandler failureHandler;

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Test
    void shouldPersistFailureStatusInDatabase() {

        Invoice invoice = new Invoice();
        invoice.setOriginalFileName("test.pdf");
        invoice.setStoragePath("invoices/test.pdf");
        invoice.setMimeType("application/pdf");
        invoice.setFileSizeBytes(1024L);
        invoice.setExtractionStatus(ExtractionStatus.PROCESSING);

        Invoice savedInvoice = invoiceRepository.saveAndFlush(invoice);

        failureHandler.markExtractionFailed(
                savedInvoice.getId(),
                "Gemini API unavailable"
        );

        Invoice updatedInvoice = invoiceRepository
                .findById(savedInvoice.getId())
                .orElseThrow();

        assertEquals(
                ExtractionStatus.FAILED,
                updatedInvoice.getExtractionStatus()
        );

        assertEquals(
                "Gemini API unavailable",
                updatedInvoice.getExtractionError()
        );
    }

    @Test
    void shouldUseDefaultMessageWhenErrorMessageIsNull() {

        Invoice invoice = new Invoice();
        invoice.setOriginalFileName("test-null-error.pdf");
        invoice.setStoragePath("invoices/test-null-error.pdf");
        invoice.setMimeType("application/pdf");
        invoice.setFileSizeBytes(1024L);
        invoice.setExtractionStatus(ExtractionStatus.PROCESSING);

        Invoice savedInvoice = invoiceRepository.saveAndFlush(invoice);

        failureHandler.markExtractionFailed(
                savedInvoice.getId(),
                null
        );

        Invoice updatedInvoice = invoiceRepository
                .findById(savedInvoice.getId())
                .orElseThrow();

        assertEquals(
                ExtractionStatus.FAILED,
                updatedInvoice.getExtractionStatus()
        );

        assertEquals(
                "Invoice extraction failed.",
                updatedInvoice.getExtractionError()
        );
    }
}
