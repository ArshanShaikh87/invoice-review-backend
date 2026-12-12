
package com.invoicereview.invoice_review_backend.service.impl;

import com.invoicereview.invoice_review_backend.entity.Invoice;
import com.invoicereview.invoice_review_backend.entity.InvoiceLineItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InvoiceValidationServiceImplTests {

    private InvoiceValidationServiceImpl validationService;

    @BeforeEach
    void setUp() {
        validationService = new InvoiceValidationServiceImpl();

    }

    private Invoice createValidInvoice() {

        Invoice invoice = new Invoice();

        invoice.setVendorName("ABC Supplies");
        invoice.setInvoiceNumber("INV-1001");
        invoice.setInvoiceDate(LocalDate.of(2026, 12, 1));
        invoice.setDueDate(LocalDate.of(2026, 12, 31));
        invoice.setCurrencyCode("INR");

        invoice.setSubtotal(new BigDecimal("1000.00"));
        invoice.setTaxTotal(new BigDecimal("180.00"));
        invoice.setTotalAmount(new BigDecimal("1180.00"));

        InvoiceLineItem item = new InvoiceLineItem();

        item.setDescription("Office Supplies");
        item.setQuantity(new BigDecimal("10"));
        item.setUnitPrice(new BigDecimal("100.00"));
        item.setTaxAmount(new BigDecimal("180.00"));
        item.setLineTotal(new BigDecimal("1000.00"));

        invoice.setLineItems(List.of(item));

        return invoice;
    }

    @Test
    void shouldPassWhenInvoiceDataIsValid() {

        Invoice invoice = createValidInvoice();

        List<String> errors =
                validationService.validateInvoice(invoice);

        assertTrue(errors.isEmpty());
    }

    @Test
    void shouldDetectInvoiceTotalMismatch() {

        Invoice invoice = createValidInvoice();

        invoice.setTotalAmount(new BigDecimal("1200.00"));

        List<String> errors =
                validationService.validateInvoice(invoice);

        assertTrue(errors.contains(
                "Subtotal plus tax total does not match invoice total."
        ));
    }

    @Test
    void shouldDetectMissingVendorName() {

        Invoice invoice = createValidInvoice();

        invoice.setVendorName(null);

        List<String> errors =
                validationService.validateInvoice(invoice);

        assertTrue(errors.contains("Vendor name is missing."));
    }

    @Test
    void shouldDetectInvalidDueDate() {

        Invoice invoice = createValidInvoice();

        invoice.setDueDate(LocalDate.of(2026, 11, 30));

        List<String> errors =
                validationService.validateInvoice(invoice);

        assertTrue(errors.contains(
                "Due date cannot be before invoice date."
        ));
    }

    @Test
    void shouldHandleNullInvoice() {

        List<String> errors =
                validationService.validateInvoice(null);

        assertEquals(1, errors.size());
        assertEquals("Invoice data is missing.", errors.get(0));
    }
}
