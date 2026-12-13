
package com.invoicereview.invoice_review_backend.service.impl;

import com.invoicereview.invoice_review_backend.dto.ai.GeminiInvoiceExtractionResponse;
import com.invoicereview.invoice_review_backend.entity.Invoice;
import com.invoicereview.invoice_review_backend.enums.DuplicateStatus;
import com.invoicereview.invoice_review_backend.enums.ExtractionStatus;
import com.invoicereview.invoice_review_backend.enums.ReviewStatus;
import com.invoicereview.invoice_review_backend.repository.InvoiceRepository;
import com.invoicereview.invoice_review_backend.service.DuplicateDetectionService;
import com.invoicereview.invoice_review_backend.service.GeminiExtractionService;
import com.invoicereview.invoice_review_backend.service.InvoiceNormalizationService;
import com.invoicereview.invoice_review_backend.service.InvoiceValidationService;
import com.invoicereview.invoice_review_backend.storage.SupabaseStorageService;
import com.invoicereview.invoice_review_backend.service.impl.InvoiceFailureHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class InvoiceExtractionServiceImplTests {

    @Mock
    private InvoiceRepository invoiceRepository;

    @Mock
    private SupabaseStorageService storageService;

    @Mock
    private GeminiExtractionService geminiExtractionService;

    @Mock
    private InvoiceNormalizationService normalizationService;

    @Mock
    private DuplicateDetectionService duplicateDetectionService;

    @Mock
    private InvoiceValidationService validationService;

    @Mock
    InvoiceFailureHandler failureHandler;

    private InvoiceExtractionServiceImpl invoiceExtractionService;

    @BeforeEach
    void setUp() {

        invoiceExtractionService = new InvoiceExtractionServiceImpl(
                invoiceRepository,
                storageService,
                geminiExtractionService,
                normalizationService,
                duplicateDetectionService,
                validationService,
                failureHandler
        );

        ReflectionTestUtils.setField(
                invoiceExtractionService,
                "aiProcessingEnabled",
                false
        );
    }

    @Test
    void shouldNotCallGeminiWhenAiProcessingIsDisabled() {

        UUID invoiceId = UUID.randomUUID();

        assertThrows(
                IllegalStateException.class,
                () -> invoiceExtractionService.extractInvoice(invoiceId)
        );

        verifyNoInteractions(
                invoiceRepository,
                storageService,
                geminiExtractionService
        );
    }

    @Test
    void shouldThrowExceptionWhenInvoiceDoesNotExist() {

        UUID invoiceId = UUID.randomUUID();

        ReflectionTestUtils.setField(
                invoiceExtractionService,
                "aiProcessingEnabled",
                true
        );

        when(invoiceRepository.findDetailById(invoiceId))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> invoiceExtractionService.extractInvoice(invoiceId)
        );

        verify(invoiceRepository).findDetailById(invoiceId);

        verifyNoInteractions(
                storageService,
                geminiExtractionService
        );
    }

    @Test
    void shouldRejectExtractionWhenInvoiceIsAlreadyCompleted() {

        UUID invoiceId = UUID.randomUUID();

        ReflectionTestUtils.setField(
                invoiceExtractionService,
                "aiProcessingEnabled",
                true
        );

        Invoice invoice = new Invoice();
        invoice.setExtractionStatus(ExtractionStatus.COMPLETED);

        when(invoiceRepository.findDetailById(invoiceId))
                .thenReturn(Optional.of(invoice));

        assertThrows(
                IllegalStateException.class,
                () -> invoiceExtractionService.extractInvoice(invoiceId)
        );

        verify(invoiceRepository).findDetailById(invoiceId);

        verifyNoInteractions(
                storageService,
                geminiExtractionService
        );
    }


    @Test
    void shouldExtractAndSaveInvoiceSuccessfully() {

        UUID invoiceId = UUID.randomUUID();

        ReflectionTestUtils.setField(
                invoiceExtractionService,
                "aiProcessingEnabled",
                true
        );

        Invoice invoice = new Invoice();
        invoice.setId(invoiceId);
        invoice.setStoragePath("invoices/test.pdf");
        invoice.setMimeType("application/pdf");
        invoice.setExtractionStatus(ExtractionStatus.UPLOADED);

        GeminiInvoiceExtractionResponse extracted =
                new GeminiInvoiceExtractionResponse(
                        "ABC Supplies",
                        "Pune",
                        "GST123",
                        "INV-101",
                        LocalDate.of(2026, 12, 1),
                        LocalDate.of(2026, 12, 31),
                        "PO-101",
                        "INR",
                        new BigDecimal("1000.00"),
                        new BigDecimal("180.00"),
                        new BigDecimal("1180.00"),
                        List.of()
                );

        when(invoiceRepository.findDetailById(invoiceId))
                .thenReturn(Optional.of(invoice));

        when(storageService.downloadFile("invoices/test.pdf"))
                .thenReturn(new byte[]{1, 2, 3});

        when(geminiExtractionService.extractInvoice(
                any(byte[].class),
                eq("application/pdf")
        )).thenReturn(extracted);

        when(normalizationService.normalizeVendorIdentity(
                "ABC Supplies",
                "GST123"
        )).thenReturn("TAX:GST123");

        when(normalizationService.normalizeInvoiceNumber("INV-101"))
                .thenReturn("INV101");

        when(duplicateDetectionService.findPossibleDuplicate(
                anyString(),
                anyString(),
                eq(invoiceId)
        )).thenReturn(Optional.empty());

        when(validationService.validateInvoice(invoice))
                .thenReturn(List.of());

        when(invoiceRepository.saveAndFlush(invoice))
                .thenReturn(invoice);

        Invoice result = invoiceExtractionService.extractInvoice(invoiceId);

        assertEquals(
                ExtractionStatus.COMPLETED,
                result.getExtractionStatus(),
                "Extraction failed because: " + result.getExtractionError()
        );
        assertEquals(ReviewStatus.PENDING, result.getReviewStatus());
        assertEquals(DuplicateStatus.CLEAR, result.getDuplicateStatus());

        assertEquals("ABC Supplies", result.getVendorName());
        assertEquals("INV-101", result.getInvoiceNumber());
        assertEquals("INR", result.getCurrencyCode());

        assertEquals(
                new BigDecimal("1180.00"),
                result.getTotalAmount()
        );

        verify(geminiExtractionService).extractInvoice(
                any(byte[].class),
                eq("application/pdf")
        );

        verify(invoiceRepository, times(2)).saveAndFlush(invoice);
    }



    @Test
    void shouldMarkInvoiceAsFailedWhenGeminiExtractionFails() {

        UUID invoiceId = UUID.randomUUID();

        ReflectionTestUtils.setField(
                invoiceExtractionService,
                "aiProcessingEnabled",
                true
        );

        Invoice invoice = new Invoice();
        invoice.setId(invoiceId);
        invoice.setStoragePath("invoices/test.pdf");
        invoice.setMimeType("application/pdf");
        invoice.setExtractionStatus(ExtractionStatus.UPLOADED);

        when(invoiceRepository.findDetailById(invoiceId))
                .thenReturn(Optional.of(invoice))
                .thenReturn(Optional.of(invoice));

        when(storageService.downloadFile("invoices/test.pdf"))
                .thenReturn(new byte[]{1, 2, 3});

        when(geminiExtractionService.extractInvoice(
                any(byte[].class),
                eq("application/pdf")
        )).thenThrow(new IllegalStateException("Gemini API unavailable"));

        when(invoiceRepository.saveAndFlush(invoice))
                .thenReturn(invoice);

        // Configure failure handler mock before executing service
        doAnswer(invocation -> {
            invoice.setExtractionStatus(ExtractionStatus.FAILED);
            invoice.setExtractionError(invocation.getArgument(1));
            return null;
        }).when(failureHandler).markExtractionFailed(
                eq(invoiceId),
                eq("Gemini API unavailable")
        );

        Invoice result = invoiceExtractionService.extractInvoice(invoiceId);

        assertEquals(ExtractionStatus.FAILED, result.getExtractionStatus());
        assertEquals("Gemini API unavailable", result.getExtractionError());

        verify(invoiceRepository).saveAndFlush(invoice);

        verify(failureHandler).markExtractionFailed(
                invoiceId,
                "Gemini API unavailable"
        );

        verify(invoiceRepository, times(2)).findDetailById(invoiceId);
    }



}
