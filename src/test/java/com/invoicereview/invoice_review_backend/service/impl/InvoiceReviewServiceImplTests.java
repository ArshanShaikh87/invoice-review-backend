
package com.invoicereview.invoice_review_backend.service.impl;

import com.invoicereview.invoice_review_backend.entity.Invoice;
import com.invoicereview.invoice_review_backend.entity.InvoiceReview;
import com.invoicereview.invoice_review_backend.entity.InvoiceFieldCorrection;
import com.invoicereview.invoice_review_backend.entity.InvoiceLineItem;
import com.invoicereview.invoice_review_backend.enums.DuplicateStatus;
import com.invoicereview.invoice_review_backend.enums.ReviewStatus;
import com.invoicereview.invoice_review_backend.repository.InvoiceLineItemRepository;
import com.invoicereview.invoice_review_backend.repository.InvoiceRepository;
import com.invoicereview.invoice_review_backend.repository.InvoiceReviewRepository;
import com.invoicereview.invoice_review_backend.repository.InvoiceFieldCorrectionRepository;
import com.invoicereview.invoice_review_backend.service.DuplicateDetectionService;
import com.invoicereview.invoice_review_backend.service.InvoiceNormalizationService;

import jakarta.persistence.EntityNotFoundException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InvoiceReviewServiceImplTests {

    @Mock
    private InvoiceRepository invoiceRepository;

    @Mock
    private InvoiceReviewRepository invoiceReviewRepository;

    @Mock
    private InvoiceFieldCorrectionRepository correctionRepository;

    @Mock
    private InvoiceLineItemRepository lineItemRepository;

    @Mock
    private InvoiceNormalizationService invoiceNormalizationService;

    @Mock
    private DuplicateDetectionService duplicateDetectionService;

    @InjectMocks
    private InvoiceReviewServiceImpl invoiceReviewService;

    private UUID invoiceId;
    private Invoice invoice;

    @BeforeEach
    void setUp() {
        invoiceId = UUID.randomUUID();

        invoice = new Invoice();
        invoice.setId(invoiceId);
    }

    @Test
    void markAsReviewedShouldUpdateInvoiceAndSaveReview() {

        when(invoiceRepository.findById(invoiceId))
                .thenReturn(Optional.of(invoice));

        when(invoiceReviewRepository.save(any(InvoiceReview.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        InvoiceReview result = invoiceReviewService.markAsReviewed(
                invoiceId,
                "Clerk 1",
                "Invoice manually checked"
        );

        assertNotNull(result);
        assertEquals(ReviewStatus.REVIEWED, invoice.getReviewStatus());
        assertEquals("MARK_REVIEWED", result.getReviewAction());
        assertEquals("Clerk 1", result.getReviewerLabel());
        assertEquals("Invoice manually checked", result.getReviewNotes());
        assertSame(invoice, result.getInvoice());

        verify(invoiceRepository).save(invoice);
        verify(invoiceReviewRepository).save(any(InvoiceReview.class));
    }

    @Test
    void markAsReviewedShouldThrowExceptionWhenInvoiceNotFound() {

        when(invoiceRepository.findById(invoiceId))
                .thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> invoiceReviewService.markAsReviewed(
                        invoiceId,
                        "Clerk 1",
                        "Manual review"
                )
        );

        verify(invoiceRepository, never()).save(any(Invoice.class));
        verify(invoiceReviewRepository, never()).save(any(InvoiceReview.class));
    }

    @Test
    void getReviewHistoryShouldReturnReviewRecords() {

        List<InvoiceReview> reviews = List.of(
                new InvoiceReview(),
                new InvoiceReview()
        );

        when(invoiceReviewRepository.findByInvoiceIdOrderByReviewedAtDesc(invoiceId))
                .thenReturn(reviews);

        List<InvoiceReview> result =
                invoiceReviewService.getReviewHistory(invoiceId);

        assertEquals(2, result.size());
        assertSame(reviews, result);

        verify(invoiceReviewRepository)
                .findByInvoiceIdOrderByReviewedAtDesc(invoiceId);
    }

    @Test
    void getCorrectionHistoryShouldReturnCorrectionRecords() {

        List<InvoiceFieldCorrection> corrections = List.of(
                new InvoiceFieldCorrection(),
                new InvoiceFieldCorrection()
        );

        when(correctionRepository.findByInvoiceIdOrderByCorrectedAtDesc(invoiceId))
                .thenReturn(corrections);

        List<InvoiceFieldCorrection> result =
                invoiceReviewService.getCorrectionHistory(invoiceId);

        assertEquals(2, result.size());
        assertSame(corrections, result);

        verify(correctionRepository)
                .findByInvoiceIdOrderByCorrectedAtDesc(invoiceId);
    }

    @Test
    void getReviewHistoryShouldReturnEmptyListWhenNoReviewsExist() {

        when(invoiceReviewRepository.findByInvoiceIdOrderByReviewedAtDesc(invoiceId))
                .thenReturn(List.of());

        List<InvoiceReview> result =
                invoiceReviewService.getReviewHistory(invoiceId);

        assertTrue(result.isEmpty());
    }

    @Test
    void getCorrectionHistoryShouldReturnEmptyListWhenNoCorrectionsExist() {

        when(correctionRepository.findByInvoiceIdOrderByCorrectedAtDesc(invoiceId))
                .thenReturn(List.of());

        List<InvoiceFieldCorrection> result =
                invoiceReviewService.getCorrectionHistory(invoiceId);

        assertTrue(result.isEmpty());
    }


    @Test
    void recordCorrectionShouldSaveInvoiceFieldCorrection() {

        when(invoiceRepository.findById(invoiceId))
                .thenReturn(Optional.of(invoice));

        when(correctionRepository.save(any(InvoiceFieldCorrection.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        InvoiceFieldCorrection result = invoiceReviewService.recordCorrection(
                invoiceId,
                null,
                "vendorName",
                "Updated Vendor"
        );

        assertNotNull(result);
        assertSame(invoice, result.getInvoice());
        assertEquals("vendorName", result.getFieldName());
        assertEquals("Updated Vendor", result.getNewValue());
        assertNull(result.getLineItem());

        verify(correctionRepository).save(any(InvoiceFieldCorrection.class));
    }

    @Test
    void recordCorrectionShouldSaveLineItemCorrection() {

        UUID lineItemId = UUID.randomUUID();

        InvoiceLineItem lineItem = mock(InvoiceLineItem.class);

        when(invoiceRepository.findById(invoiceId))
                .thenReturn(Optional.of(invoice));

        when(lineItemRepository.findById(lineItemId))
                .thenReturn(Optional.of(lineItem));

        when(lineItem.getInvoice()).thenReturn(invoice);


        when(correctionRepository.save(any(InvoiceFieldCorrection.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        InvoiceFieldCorrection result = invoiceReviewService.recordCorrection(
                invoiceId,
                lineItemId,
                "description",
                "Updated Description"
        );

        assertNotNull(result);
        assertSame(lineItem, result.getLineItem());
        assertEquals("description", result.getFieldName());
        assertEquals("Updated Description", result.getNewValue());

        verify(correctionRepository).save(any(InvoiceFieldCorrection.class));
    }

    @Test
    void recordCorrectionShouldThrowExceptionWhenInvoiceNotFound() {

        when(invoiceRepository.findById(invoiceId))
                .thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> invoiceReviewService.recordCorrection(
                        invoiceId,
                        null,
                        "vendorName",
                        "Updated Vendor"
                )
        );

        verify(correctionRepository, never()).save(any());
    }

    @Test
    void recordCorrectionShouldThrowExceptionWhenLineItemNotFound() {

        UUID lineItemId = UUID.randomUUID();

        when(invoiceRepository.findById(invoiceId))
                .thenReturn(Optional.of(invoice));

        when(lineItemRepository.findById(lineItemId))
                .thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> invoiceReviewService.recordCorrection(
                        invoiceId,
                        lineItemId,
                        "description",
                        "Updated Description"
                )
        );

        verify(correctionRepository, never()).save(any());
    }

    @Test
    void recordCorrectionShouldRejectLineItemFromAnotherInvoice() {

        UUID lineItemId = UUID.randomUUID();

        Invoice anotherInvoice = new Invoice();
        anotherInvoice.setId(UUID.randomUUID());
        InvoiceLineItem lineItem = mock(InvoiceLineItem.class);

        when(invoiceRepository.findById(invoiceId))
                .thenReturn(Optional.of(invoice));

        when(lineItemRepository.findById(lineItemId))
                .thenReturn(Optional.of(lineItem));

        when(lineItem.getInvoice()).thenReturn(anotherInvoice);

        assertThrows(
                IllegalArgumentException.class,
                () -> invoiceReviewService.recordCorrection(
                        invoiceId,
                        lineItemId,
                        "description",
                        "Updated Description"
                )
        );

        verify(correctionRepository, never()).save(any());
    }

    @Test
    void recordCorrectionShouldRejectBlankFieldName() {

        assertThrows(
                IllegalArgumentException.class,
                () -> invoiceReviewService.recordCorrection(
                        invoiceId,
                        null,
                        " ",
                        "Updated Vendor"
                )
        );

        verify(correctionRepository, never()).save(any());
    }


    @Test
    void recordCorrectionShouldMarkPossibleDuplicateWhenMatchExists() {

        invoice.setNormalizedVendorIdentity("TAX:27ABCDE1234F1Z5");
        invoice.setNormalizedInvoiceNumber("INV2026001");

        Invoice existingInvoice = new Invoice();
        existingInvoice.setId(UUID.randomUUID());

        when(invoiceRepository.findById(invoiceId))
                .thenReturn(Optional.of(invoice));

        when(invoiceNormalizationService.normalizeVendorIdentity(
                "ABC Supplies", null
        )).thenReturn("TAX:27ABCDE1234F1Z5");

        when(duplicateDetectionService.findPossibleDuplicate(
                "TAX:27ABCDE1234F1Z5",
                "INV2026001",
                invoiceId
        )).thenReturn(Optional.of(existingInvoice));

        // FIX: correction save ko stub karo
        when(correctionRepository.save(any(InvoiceFieldCorrection.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        InvoiceFieldCorrection correction = invoiceReviewService.recordCorrection(
                invoiceId,
                null,
                "vendorName",
                "ABC Supplies"
        );

        assertNotNull(correction);
        assertEquals(DuplicateStatus.POSSIBLE_DUPLICATE, invoice.getDuplicateStatus());
        assertEquals(existingInvoice, invoice.getMatchedInvoice());

        verify(duplicateDetectionService).findPossibleDuplicate(
                "TAX:27ABCDE1234F1Z5",
                "INV2026001",
                invoiceId
        );
    }

    @Test
    void recordCorrectionShouldMarkClearWhenNoDuplicateExists() {

        invoice.setNormalizedVendorIdentity("TAX:27ABCDE1234F1Z5");

        when(invoiceRepository.findById(invoiceId))
                .thenReturn(Optional.of(invoice));

        // FIX: service invoice number ko dobara normalize karti hai, isliye stub zaroori hai
        when(invoiceNormalizationService.normalizeInvoiceNumber("INV-2026-001"))
                .thenReturn("INV2026001");

        when(duplicateDetectionService.findPossibleDuplicate(
                "TAX:27ABCDE1234F1Z5",
                "INV2026001",
                invoiceId
        )).thenReturn(Optional.empty());

        when(correctionRepository.save(any(InvoiceFieldCorrection.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        invoiceReviewService.recordCorrection(
                invoiceId,
                null,
                "invoiceNumber",
                "INV-2026-001"
        );

        assertEquals(DuplicateStatus.CLEAR, invoice.getDuplicateStatus());
        assertNull(invoice.getMatchedInvoice());
    }

    @Test
    void recordCorrectionShouldNotCheckDuplicateWhenNormalizedValuesAreMissing() {

        invoice.setNormalizedVendorIdentity(null);
        invoice.setNormalizedInvoiceNumber(null);

        when(invoiceRepository.findById(invoiceId))
                .thenReturn(Optional.of(invoice));

        when(correctionRepository.save(any(InvoiceFieldCorrection.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        invoiceReviewService.recordCorrection(
                invoiceId,
                null,
                "vendorName",
                "ABC Supplies"
        );

        assertEquals(DuplicateStatus.NOT_CHECKED, invoice.getDuplicateStatus());
        assertNull(invoice.getMatchedInvoice());

        verifyNoInteractions(duplicateDetectionService);
    }


}
