
package com.invoicereview.invoice_review_backend.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.invoicereview.invoice_review_backend.dto.ai.GeminiInvoiceExtractionResponse;
import com.invoicereview.invoice_review_backend.entity.Invoice;
import com.invoicereview.invoice_review_backend.entity.InvoiceLineItem;
import com.invoicereview.invoice_review_backend.enums.DuplicateStatus;
import com.invoicereview.invoice_review_backend.enums.ExtractionStatus;
import com.invoicereview.invoice_review_backend.enums.ReviewStatus;
import com.invoicereview.invoice_review_backend.repository.InvoiceRepository;
import com.invoicereview.invoice_review_backend.service.DuplicateDetectionService;
import com.invoicereview.invoice_review_backend.service.GeminiExtractionService;
import com.invoicereview.invoice_review_backend.service.InvoiceExtractionService;
import com.invoicereview.invoice_review_backend.service.InvoiceNormalizationService;
import com.invoicereview.invoice_review_backend.service.InvoiceValidationService;
import com.invoicereview.invoice_review_backend.storage.SupabaseStorageService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class InvoiceExtractionServiceImpl implements InvoiceExtractionService {

    private final InvoiceRepository invoiceRepository;
    private final SupabaseStorageService storageService;
    private final GeminiExtractionService geminiExtractionService;
    private final InvoiceNormalizationService normalizationService;
    private final DuplicateDetectionService duplicateDetectionService;
    private final InvoiceValidationService validationService;
    private final ObjectMapper objectMapper;
    private final InvoiceFailureHandler failureHandler;

    @Value("${invoice.ai.processing-enabled:false}")
    private boolean aiProcessingEnabled;

    public InvoiceExtractionServiceImpl(
            InvoiceRepository invoiceRepository,
            SupabaseStorageService storageService,
            GeminiExtractionService geminiExtractionService,
            InvoiceNormalizationService normalizationService,
            DuplicateDetectionService duplicateDetectionService,
            InvoiceValidationService validationService,
            InvoiceFailureHandler failureHandler) {

        this.invoiceRepository = invoiceRepository;
        this.storageService = storageService;
        this.geminiExtractionService = geminiExtractionService;
        this.normalizationService = normalizationService;
        this.duplicateDetectionService = duplicateDetectionService;
        this.validationService = validationService;
        this.objectMapper = new ObjectMapper().findAndRegisterModules();
        this.failureHandler = failureHandler;
    }

    @Override

    public Invoice extractInvoice(UUID invoiceId) {

        if (!aiProcessingEnabled) {
            throw new IllegalStateException(
                    "AI invoice processing is currently disabled."
            );
        }

        Invoice invoice = invoiceRepository.findDetailById(invoiceId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invoice not found: " + invoiceId
                ));

        if (invoice.getExtractionStatus() != ExtractionStatus.UPLOADED
                && invoice.getExtractionStatus() != ExtractionStatus.FAILED) {

            throw new IllegalStateException(
                    "Only uploaded or failed invoices can be extracted."
            );
        }

        try {
            invoice.setExtractionStatus(ExtractionStatus.PROCESSING);
            invoice.setExtractionError(null);
            invoiceRepository.saveAndFlush(invoice);

            byte[] fileBytes = storageService.downloadFile(
                    invoice.getStoragePath()
            );

            GeminiInvoiceExtractionResponse extracted =
                    geminiExtractionService.extractInvoice(
                            fileBytes,
                            invoice.getMimeType()
                    );

            if (extracted == null) {
                throw new IllegalStateException(
                        "Gemini returned an empty extraction result."
                );
            }

            updateInvoiceFields(invoice, extracted);

            invoice.clearLineItems();

            if (extracted.lineItems() != null) {
                for (var extractedItem : extracted.lineItems()) {

                    InvoiceLineItem item = new InvoiceLineItem();

                    item.setLineNumber(extractedItem.lineNumber());
                    item.setDescription(extractedItem.description());
                    item.setQuantity(extractedItem.quantity());
                    item.setUnitPrice(extractedItem.unitPrice());
                    item.setTaxRate(extractedItem.taxRate());
                    item.setTaxAmount(extractedItem.taxAmount());
                    item.setLineTotal(extractedItem.lineTotal());

                    invoice.addLineItem(item);
                }
            }

            updateDuplicateStatus(invoice);

            List<String> validationErrors =
                    validationService.validateInvoice(invoice);

            ObjectNode extractedData =
                    objectMapper.valueToTree(extracted);

            extractedData.putPOJO("validationErrors", validationErrors);
            invoice.setExtractedData(extractedData);

            invoice.setExtractionStatus(ExtractionStatus.COMPLETED);

            if (!validationErrors.isEmpty()
                    || invoice.getDuplicateStatus()
                    == DuplicateStatus.POSSIBLE_DUPLICATE) {

                invoice.setReviewStatus(ReviewStatus.NEEDS_ATTENTION);

            } else {
                invoice.setReviewStatus(ReviewStatus.PENDING);
            }

            return invoiceRepository.saveAndFlush(invoice);

        } catch (Exception exception) {

        try {
            failureHandler.markExtractionFailed(
                    invoiceId,
                    exception.getMessage()
            );
        } catch (Exception failureException) {
            // Failure status could not be persisted.
            // Do not hide the original extraction failure.
        }

        return invoiceRepository.findDetailById(invoiceId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invoice not found: " + invoiceId
                        ));
    }
    }

    private void updateInvoiceFields(
            Invoice invoice,
            GeminiInvoiceExtractionResponse extracted) {

        invoice.setVendorName(extracted.vendorName());
        invoice.setVendorAddress(extracted.vendorAddress());
        invoice.setVendorTaxId(extracted.vendorTaxId());
        invoice.setInvoiceNumber(extracted.invoiceNumber());
        invoice.setInvoiceDate(extracted.invoiceDate());
        invoice.setDueDate(extracted.dueDate());
        invoice.setPoNumber(extracted.poNumber());

        invoice.setCurrencyCode(
                extracted.currencyCode() == null
                        ? null
                        : extracted.currencyCode().toUpperCase()
        );

        invoice.setSubtotal(extracted.subtotal());
        invoice.setTaxTotal(extracted.taxTotal());
        invoice.setTotalAmount(extracted.totalAmount());

        invoice.setNormalizedVendorIdentity(
                normalizationService.normalizeVendorIdentity(
                        extracted.vendorName(),
                        extracted.vendorTaxId()
                )
        );

        invoice.setNormalizedInvoiceNumber(
                normalizationService.normalizeInvoiceNumber(
                        extracted.invoiceNumber()
                )
        );
    }

    private void updateDuplicateStatus(Invoice invoice) {

        String vendorIdentity = invoice.getNormalizedVendorIdentity();
        String invoiceNumber = invoice.getNormalizedInvoiceNumber();

        if (vendorIdentity == null || vendorIdentity.isBlank()
                || invoiceNumber == null || invoiceNumber.isBlank()) {

            invoice.setDuplicateStatus(DuplicateStatus.NOT_CHECKED);
            invoice.setMatchedInvoice(null);
            return;
        }

        var possibleDuplicate =
                duplicateDetectionService.findPossibleDuplicate(
                        vendorIdentity,
                        invoiceNumber,
                        invoice.getId()
                );

        if (possibleDuplicate.isPresent()) {

            invoice.setDuplicateStatus(DuplicateStatus.POSSIBLE_DUPLICATE);
            invoice.setMatchedInvoice(possibleDuplicate.get());

        } else {

            invoice.setDuplicateStatus(DuplicateStatus.CLEAR);
            invoice.setMatchedInvoice(null);
        }
    }
}
