
package com.invoicereview.invoice_review_backend.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InvoiceNormalizationServiceImplTests {

    private InvoiceNormalizationServiceImpl normalizationService;

    @BeforeEach
    void setUp() {
        normalizationService = new InvoiceNormalizationServiceImpl();
    }

    @Test
    void shouldNormalizeVendorName() {
        String result = normalizationService.normalizeVendorIdentity(
                "ABC Supplies Pvt. Ltd.",
                null
        );

        assertEquals("NAME:ABC SUPPLIES PVT LTD", result);
    }

    @Test
    void shouldPrioritizeTaxIdOverVendorName() {
        String result = normalizationService.normalizeVendorIdentity(
                "ABC Supplies",
                "27ABCDE1234F1Z5"
        );

        assertEquals("TAX:27ABCDE1234F1Z5", result);
    }

    @Test
    void shouldNormalizeVendorNameWhenTaxIdIsBlank() {
        String result = normalizationService.normalizeVendorIdentity(
                "ABC Supplies",
                " "
        );

        assertEquals("NAME:ABC SUPPLIES", result);
    }

    @Test
    void shouldNormalizeInvoiceNumber() {
        String result = normalizationService.normalizeInvoiceNumber(
                "inv-2026/001"
        );

        assertEquals("INV2026001", result);
    }

    @Test
    void shouldReturnNullWhenVendorDetailsAreMissing() {
        String result = normalizationService.normalizeVendorIdentity(
                null,
                null
        );

        assertNull(result);
    }

    @Test
    void shouldReturnNullWhenInvoiceNumberIsBlank() {
        String result = normalizationService.normalizeInvoiceNumber(" ");

        assertNull(result);
    }
}
