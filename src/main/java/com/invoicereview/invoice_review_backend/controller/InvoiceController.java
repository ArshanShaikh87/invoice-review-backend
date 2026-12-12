
package com.invoicereview.invoice_review_backend.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.invoicereview.invoice_review_backend.dto.response.InvoiceDetailResponse;
import com.invoicereview.invoice_review_backend.dto.response.InvoiceListResponse;
import com.invoicereview.invoice_review_backend.entity.Invoice;
import com.invoicereview.invoice_review_backend.service.InvoiceService;
import com.invoicereview.invoice_review_backend.util.InvoiceMapper;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    private final InvoiceService invoiceService;
    private final InvoiceMapper invoiceMapper;

    public InvoiceController(
            InvoiceService invoiceService,
            InvoiceMapper invoiceMapper) {
        this.invoiceService = invoiceService;
        this.invoiceMapper = invoiceMapper;
    }

    @GetMapping
    public ResponseEntity<List<InvoiceListResponse>> getAllInvoices() {

        List<InvoiceListResponse> invoices = invoiceService.getAllInvoices()
                .stream()
                .map(InvoiceMapper::toListResponse)
                .toList();

        return ResponseEntity.ok(invoices);
    }

    @GetMapping("/{id}")
    public ResponseEntity<InvoiceDetailResponse> getInvoiceById(
            @PathVariable UUID id) {

        Invoice invoice = invoiceService.getInvoiceById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Invoice not found with ID: " + id
                ));

        return ResponseEntity.ok(
                invoiceMapper.toDetailResponse(invoice)
        );
    }
}
