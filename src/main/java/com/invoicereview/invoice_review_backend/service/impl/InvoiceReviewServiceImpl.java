package com.invoicereview.invoice_review_backend.service.impl;

import com.invoicereview.invoice_review_backend.entity.Invoice;
import com.invoicereview.invoice_review_backend.entity.InvoiceReview;
import com.invoicereview.invoice_review_backend.entity.InvoiceFieldCorrection;
import com.invoicereview.invoice_review_backend.enums.DuplicateStatus;
import com.invoicereview.invoice_review_backend.enums.ReviewStatus;
import com.invoicereview.invoice_review_backend.repository.InvoiceRepository;
import com.invoicereview.invoice_review_backend.repository.InvoiceReviewRepository;
import com.invoicereview.invoice_review_backend.repository.InvoiceFieldCorrectionRepository;
import com.invoicereview.invoice_review_backend.service.InvoiceReviewService;
import com.invoicereview.invoice_review_backend.entity.InvoiceLineItem;
import com.invoicereview.invoice_review_backend.repository.InvoiceLineItemRepository;
import com.invoicereview.invoice_review_backend.service.InvoiceNormalizationService;
import jakarta.persistence.EntityNotFoundException;
import com.invoicereview.invoice_review_backend.service.DuplicateDetectionService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

@Service
@Transactional
public class InvoiceReviewServiceImpl implements InvoiceReviewService {

    private final InvoiceRepository invoiceRepository;
    private final InvoiceReviewRepository invoiceReviewRepository;
    private final InvoiceFieldCorrectionRepository correctionRepository;
    private final InvoiceLineItemRepository lineItemRepository;
    private final InvoiceNormalizationService invoiceNormalizationService;
    private final DuplicateDetectionService duplicateDetectionService;

    public InvoiceReviewServiceImpl(
            InvoiceRepository invoiceRepository,
            InvoiceReviewRepository invoiceReviewRepository,
            InvoiceFieldCorrectionRepository correctionRepository,
            InvoiceLineItemRepository lineItemRepository,
            InvoiceNormalizationService invoiceNormalizationService,
            DuplicateDetectionService duplicateDetectionService

    ) {
        this.invoiceRepository = invoiceRepository;
        this.invoiceReviewRepository = invoiceReviewRepository;
        this.correctionRepository = correctionRepository;
        this.lineItemRepository = lineItemRepository;
        this.invoiceNormalizationService = invoiceNormalizationService;
        this.duplicateDetectionService = duplicateDetectionService;
    }

    @Override
    public InvoiceReview markAsReviewed(
            UUID invoiceId,
            String reviewerLabel,
            String reviewNotes
    ) {
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Invoice not found with ID: " + invoiceId
                        )
                );

        invoice.setReviewStatus(ReviewStatus.REVIEWED);

        invoiceRepository.save(invoice);

        InvoiceReview review = new InvoiceReview();
        review.setInvoice(invoice);
        review.setReviewAction("MARK_REVIEWED");
        review.setReviewerLabel(reviewerLabel);
        review.setReviewNotes(reviewNotes);

        return invoiceReviewRepository.save(review);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InvoiceReview> getReviewHistory(UUID invoiceId) {
        return invoiceReviewRepository
                .findByInvoiceIdOrderByReviewedAtDesc(invoiceId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InvoiceFieldCorrection> getCorrectionHistory(UUID invoiceId) {
        return correctionRepository
                .findByInvoiceIdOrderByCorrectedAtDesc(invoiceId);
    }



    @Override
    public InvoiceFieldCorrection recordCorrection(
            UUID invoiceId,
            UUID lineItemId,
            String fieldName,
            String newValue
    ) {
        if (fieldName == null || fieldName.isBlank()) {
            throw new IllegalArgumentException("Field name is required");
        }

        if (newValue == null || newValue.isBlank()) {
            throw new IllegalArgumentException("Corrected value is required");
        }

        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Invoice not found with ID: " + invoiceId
                ));

        String oldValue;

        if (lineItemId == null) {
            oldValue = updateInvoiceField(invoice, fieldName, newValue);
        } else {
            InvoiceLineItem lineItem = lineItemRepository.findById(lineItemId)
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Invoice line item not found with ID: " + lineItemId
                    ));

            if (lineItem.getInvoice().getId() == null ||
                    !lineItem.getInvoice().getId().equals(invoiceId)) {
                throw new IllegalArgumentException(
                        "Line item does not belong to this invoice"
                );
            }

            oldValue = updateLineItemField(lineItem, fieldName, newValue);
        }

        InvoiceFieldCorrection correction = new InvoiceFieldCorrection();
        correction.setInvoice(invoice);
        correction.setFieldName(fieldName);
        correction.setOldValue(oldValue);
        correction.setNewValue(newValue);

        if (lineItemId != null) {
            correction.setLineItem(
                    lineItemRepository.findById(lineItemId)
                            .orElseThrow(() -> new EntityNotFoundException(
                                    "Invoice line item not found"
                            ))
            );
        }
        // Recheck duplicates only when vendor identity or invoice number changes.
        if (lineItemId == null &&
                (fieldName.equals("vendorName") ||
                        fieldName.equals("vendorTaxId") ||
                        fieldName.equals("invoiceNumber"))) {

            String normalizedVendorIdentity = invoice.getNormalizedVendorIdentity();
            String normalizedInvoiceNumber = invoice.getNormalizedInvoiceNumber();

            if (normalizedVendorIdentity == null || normalizedVendorIdentity.isBlank()
                    || normalizedInvoiceNumber == null || normalizedInvoiceNumber.isBlank()) {

                invoice.setDuplicateStatus(DuplicateStatus.NOT_CHECKED);
                invoice.setMatchedInvoice(null);

            } else {

                Optional<Invoice> possibleDuplicate =
                        duplicateDetectionService.findPossibleDuplicate(
                                normalizedVendorIdentity,
                                normalizedInvoiceNumber,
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

        invoiceRepository.save(invoice);

        return correctionRepository.save(correction);
    }

    private String updateInvoiceField(
            Invoice invoice,
            String fieldName,
            String newValue
    ) {
        String oldValue;

        switch (fieldName) {
            case "vendorName" -> {
                oldValue = invoice.getVendorName();
                invoice.setVendorName(newValue.trim());

                invoice.setNormalizedVendorIdentity(
                        invoiceNormalizationService.normalizeVendorIdentity(
                                invoice.getVendorName(),
                                invoice.getVendorTaxId()
                        )
                );
            }
            case "vendorAddress" -> {
                oldValue = invoice.getVendorAddress();
                invoice.setVendorAddress(newValue.trim());
            }
            case "vendorTaxId" -> {
                oldValue = invoice.getVendorTaxId();
                invoice.setVendorTaxId(newValue.trim());

                invoice.setNormalizedVendorIdentity(
                        invoiceNormalizationService.normalizeVendorIdentity(
                                invoice.getVendorName(),
                                invoice.getVendorTaxId()
                        )
                );
            }
            case "invoiceNumber" -> {
                oldValue = invoice.getInvoiceNumber();
                invoice.setInvoiceNumber(newValue.trim());

                invoice.setNormalizedInvoiceNumber(
                        invoiceNormalizationService.normalizeInvoiceNumber(
                                invoice.getInvoiceNumber()
                        )
                );
            }
            case "invoiceDate" -> {
                oldValue = Objects.toString(invoice.getInvoiceDate(), null);
                invoice.setInvoiceDate(LocalDate.parse(newValue));
            }
            case "dueDate" -> {
                oldValue = Objects.toString(invoice.getDueDate(), null);
                invoice.setDueDate(LocalDate.parse(newValue));
            }
            case "poNumber" -> {
                oldValue = invoice.getPoNumber();
                invoice.setPoNumber(newValue.trim());
            }
            case "currencyCode" -> {
                oldValue = invoice.getCurrencyCode();

                if (!newValue.trim().matches("[A-Za-z]{3}")) {
                    throw new IllegalArgumentException(
                            "Currency code must contain exactly 3 letters"
                    );
                }

                invoice.setCurrencyCode(newValue.trim().toUpperCase());
            }
            case "subtotal" -> {
                oldValue = Objects.toString(invoice.getSubtotal(), null);
                invoice.setSubtotal(new BigDecimal(newValue));
            }
            case "taxTotal" -> {
                oldValue = Objects.toString(invoice.getTaxTotal(), null);
                invoice.setTaxTotal(new BigDecimal(newValue));
            }
            case "totalAmount" -> {
                oldValue = Objects.toString(invoice.getTotalAmount(), null);
                invoice.setTotalAmount(new BigDecimal(newValue));
            }
            default -> throw new IllegalArgumentException(
                    "Invoice field cannot be corrected: " + fieldName
            );
        }

        return oldValue;
    }

    private String updateLineItemField(
            InvoiceLineItem lineItem,
            String fieldName,
            String newValue
    ) {
        String oldValue;

        switch (fieldName) {
            case "description" -> {
                oldValue = lineItem.getDescription();
                lineItem.setDescription(newValue.trim());
            }
            case "quantity" -> {
                oldValue = Objects.toString(lineItem.getQuantity(), null);
                lineItem.setQuantity(new BigDecimal(newValue));
            }
            case "unitPrice" -> {
                oldValue = Objects.toString(lineItem.getUnitPrice(), null);
                lineItem.setUnitPrice(new BigDecimal(newValue));
            }
            case "taxRate" -> {
                oldValue = Objects.toString(lineItem.getTaxRate(), null);
                lineItem.setTaxRate(new BigDecimal(newValue));
            }
            case "taxAmount" -> {
                oldValue = Objects.toString(lineItem.getTaxAmount(), null);
                lineItem.setTaxAmount(new BigDecimal(newValue));
            }
            case "lineTotal" -> {
                oldValue = Objects.toString(lineItem.getLineTotal(), null);
                lineItem.setLineTotal(new BigDecimal(newValue));
            }
            default -> throw new IllegalArgumentException(
                    "Line item field cannot be corrected: " + fieldName
            );
        }

        return oldValue;
    }


}