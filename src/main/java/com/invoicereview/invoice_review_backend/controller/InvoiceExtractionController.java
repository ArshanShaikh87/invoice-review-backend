
package com.invoicereview.invoice_review_backend.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.invoicereview.invoice_review_backend.dto.response.InvoiceDetailResponse;
import com.invoicereview.invoice_review_backend.entity.Invoice;
import com.invoicereview.invoice_review_backend.service.InvoiceExtractionService;
import com.invoicereview.invoice_review_backend.util.InvoiceMapper;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceExtractionController {

    private final InvoiceExtractionService invoiceExtractionService;
    private final InvoiceMapper invoiceMapper;

    public InvoiceExtractionController(
            InvoiceExtractionService invoiceExtractionService,
            InvoiceMapper invoiceMapper) {

        this.invoiceExtractionService = invoiceExtractionService;
        this.invoiceMapper = invoiceMapper;
    }

    @PostMapping("/{invoiceId}/extract")
    public ResponseEntity<InvoiceDetailResponse> extractInvoice(
            @PathVariable UUID invoiceId) {

        Invoice invoice = invoiceExtractionService.extractInvoice(invoiceId);

        return ResponseEntity.ok(
                invoiceMapper.toDetailResponse(invoice)
        );
    }
}
