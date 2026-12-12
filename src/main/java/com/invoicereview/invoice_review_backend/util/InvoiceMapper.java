
package com.invoicereview.invoice_review_backend.util;

import java.util.List;

import org.springframework.stereotype.Component;

import com.invoicereview.invoice_review_backend.dto.response.InvoiceDetailResponse;
import com.invoicereview.invoice_review_backend.dto.response.InvoiceLineItemResponse;
import com.invoicereview.invoice_review_backend.dto.response.InvoiceListResponse;
import com.invoicereview.invoice_review_backend.entity.Invoice;
import com.invoicereview.invoice_review_backend.entity.InvoiceLineItem;
import com.invoicereview.invoice_review_backend.dto.response.InvoiceReviewResponse;
import com.invoicereview.invoice_review_backend.dto.response.InvoiceFieldCorrectionResponse;
import com.invoicereview.invoice_review_backend.entity.InvoiceReview;
import com.invoicereview.invoice_review_backend.entity.InvoiceFieldCorrection;

@Component
public class InvoiceMapper {

    public static InvoiceListResponse toListResponse(Invoice invoice) {
        return new InvoiceListResponse(
                invoice.getId(),
                invoice.getOriginalFileName(),
                invoice.getVendorName(),
                invoice.getInvoiceNumber(),
                invoice.getInvoiceDate(),
                invoice.getDueDate(),
                invoice.getCurrencyCode(),
                invoice.getTotalAmount(),
                invoice.getExtractionStatus(),
                invoice.getReviewStatus(),
                invoice.getDuplicateStatus(),
                invoice.getCreatedAt()
        );
    }

    public InvoiceDetailResponse toDetailResponse(Invoice invoice) {

        List<InvoiceLineItemResponse> lineItems =
                invoice.getLineItems() == null
                        ? List.of()
                        : invoice.getLineItems()
                        .stream()
                        .map(this::toLineItemResponse)
                        .toList();

        return new InvoiceDetailResponse(
                invoice.getId(),
                invoice.getOriginalFileName(),
                invoice.getVendorName(),
                invoice.getVendorAddress(),
                invoice.getVendorTaxId(),
                invoice.getInvoiceNumber(),
                invoice.getInvoiceDate(),
                invoice.getDueDate(),
                invoice.getPoNumber(),
                invoice.getCurrencyCode(),
                invoice.getSubtotal(),
                invoice.getTaxTotal(),
                invoice.getTotalAmount(),
                invoice.getExtractedData(),
                invoice.getExtractionStatus(),
                invoice.getReviewStatus(),
                invoice.getDuplicateStatus(),
                invoice.getMatchedInvoice() == null
                        ? null
                        : invoice.getMatchedInvoice().getId(),
                invoice.getExtractionError(),
                invoice.getCreatedAt(),
                invoice.getUpdatedAt(),
                lineItems
        );
    }

    public InvoiceLineItemResponse toLineItemResponse(
            InvoiceLineItem lineItem) {

        return new InvoiceLineItemResponse(
                lineItem.getId(),
                lineItem.getLineNumber(),
                lineItem.getDescription(),
                lineItem.getQuantity(),
                lineItem.getUnitPrice(),
                lineItem.getTaxRate(),
                lineItem.getTaxAmount(),
                lineItem.getLineTotal()
        );
    }

    public InvoiceReviewResponse toReviewResponse(InvoiceReview review) {

        return new InvoiceReviewResponse(
                review.getId(),
                review.getReviewAction(),
                review.getReviewerLabel(),
                review.getReviewNotes(),
                review.getReviewedAt()
        );
    }

    public InvoiceFieldCorrectionResponse toCorrectionResponse(
            InvoiceFieldCorrection correction) {

        return new InvoiceFieldCorrectionResponse(
                correction.getId(),
                correction.getLineItem() == null
                        ? null
                        : correction.getLineItem().getId(),
                correction.getFieldName(),
                correction.getOldValue(),
                correction.getNewValue(),
                correction.getCorrectedAt()
        );
    }

}
