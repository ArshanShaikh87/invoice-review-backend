
package com.invoicereview.invoice_review_backend.service.impl;

import com.invoicereview.invoice_review_backend.entity.Invoice;
import com.invoicereview.invoice_review_backend.repository.InvoiceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DuplicateDetectionServiceImplTests {

    private InvoiceRepository invoiceRepository;
    private DuplicateDetectionServiceImpl duplicateDetectionService;

    @BeforeEach
    void setUp() {
        invoiceRepository = mock(InvoiceRepository.class);
        duplicateDetectionService =
                new DuplicateDetectionServiceImpl(invoiceRepository);
    }

    @Test
    void shouldFindMatchingDuplicateInvoice() {

        UUID currentInvoiceId = UUID.randomUUID();

        Invoice existingInvoice = new Invoice();

        when(invoiceRepository
                .findFirstByNormalizedVendorIdentityAndNormalizedInvoiceNumberAndIdNot(
                        "abc-supplies",
                        "inv-1001",
                        currentInvoiceId
                )).thenReturn(Optional.of(existingInvoice));

        Optional<Invoice> result =
                duplicateDetectionService.findPossibleDuplicate(
                        "abc-supplies",
                        "inv-1001",
                        currentInvoiceId
                );

        assertTrue(result.isPresent());
        assertSame(existingInvoice, result.get());
    }

    @Test
    void shouldReturnEmptyWhenNoDuplicateExists() {

        UUID currentInvoiceId = UUID.randomUUID();

        when(invoiceRepository
                .findFirstByNormalizedVendorIdentityAndNormalizedInvoiceNumberAndIdNot(
                        "abc-supplies",
                        "inv-1002",
                        currentInvoiceId
                )).thenReturn(Optional.empty());

        Optional<Invoice> result =
                duplicateDetectionService.findPossibleDuplicate(
                        "abc-supplies",
                        "inv-1002",
                        currentInvoiceId
                );

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldNotSearchWhenVendorIdentityIsMissing() {

        Optional<Invoice> result =
                duplicateDetectionService.findPossibleDuplicate(
                        null,
                        "inv-1001",
                        UUID.randomUUID()
                );

        assertTrue(result.isEmpty());
        verifyNoInteractions(invoiceRepository);
    }

    @Test
    void shouldNotSearchWhenInvoiceNumberIsMissing() {

        Optional<Invoice> result =
                duplicateDetectionService.findPossibleDuplicate(
                        "abc-supplies",
                        " ",
                        UUID.randomUUID()
                );

        assertTrue(result.isEmpty());
        verifyNoInteractions(invoiceRepository);
    }
}
