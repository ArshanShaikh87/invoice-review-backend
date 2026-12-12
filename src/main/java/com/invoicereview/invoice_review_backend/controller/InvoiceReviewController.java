
package com.invoicereview.invoice_review_backend.controller;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.invoicereview.invoice_review_backend.dto.request.InvoiceFieldCorrectionRequest;
import com.invoicereview.invoice_review_backend.dto.request.MarkInvoiceReviewedRequest;
import com.invoicereview.invoice_review_backend.dto.response.InvoiceFieldCorrectionResponse;
import com.invoicereview.invoice_review_backend.dto.response.InvoiceReviewResponse;
import com.invoicereview.invoice_review_backend.entity.InvoiceFieldCorrection;
import com.invoicereview.invoice_review_backend.entity.InvoiceReview;
import com.invoicereview.invoice_review_backend.service.InvoiceReviewService;
import com.invoicereview.invoice_review_backend.util.InvoiceMapper;

@RestController
@RequestMapping("/api/invoices/{invoiceId}")
public class InvoiceReviewController {

    private final InvoiceReviewService invoiceReviewService;
    private final InvoiceMapper invoiceMapper;

    public InvoiceReviewController(
            InvoiceReviewService invoiceReviewService,
            InvoiceMapper invoiceMapper) {
        this.invoiceReviewService = invoiceReviewService;
        this.invoiceMapper = invoiceMapper;
    }

    @PostMapping("/review")
    public ResponseEntity<InvoiceReviewResponse> markAsReviewed(
            @PathVariable UUID invoiceId,
            @Valid @RequestBody MarkInvoiceReviewedRequest request) {

        InvoiceReview review = invoiceReviewService.markAsReviewed(
                invoiceId,
                request.reviewerLabel(),
                request.reviewNotes()
        );

        return ResponseEntity.ok(
                invoiceMapper.toReviewResponse(review)
        );
    }

    @PostMapping("/corrections")
    public ResponseEntity<InvoiceFieldCorrectionResponse> recordCorrection(
            @PathVariable UUID invoiceId,
            @Valid @RequestBody InvoiceFieldCorrectionRequest request) {

        InvoiceFieldCorrection correction =
                invoiceReviewService.recordCorrection(
                        invoiceId,
                        request.lineItemId(),
                        request.fieldName(),
                        request.newValue()
                );

        return ResponseEntity.ok(
                invoiceMapper.toCorrectionResponse(correction)
        );
    }

    @GetMapping("/reviews")
    public ResponseEntity<List<InvoiceReviewResponse>> getReviewHistory(
            @PathVariable UUID invoiceId) {

        List<InvoiceReviewResponse> reviews =
                invoiceReviewService.getReviewHistory(invoiceId)
                        .stream()
                        .map(invoiceMapper::toReviewResponse)
                        .toList();

        return ResponseEntity.ok(reviews);
    }

    @GetMapping("/corrections")
    public ResponseEntity<List<InvoiceFieldCorrectionResponse>> getCorrectionHistory(
            @PathVariable UUID invoiceId) {

        List<InvoiceFieldCorrectionResponse> corrections =
                invoiceReviewService.getCorrectionHistory(invoiceId)
                        .stream()
                        .map(invoiceMapper::toCorrectionResponse)
                        .toList();

        return ResponseEntity.ok(corrections);
    }
}