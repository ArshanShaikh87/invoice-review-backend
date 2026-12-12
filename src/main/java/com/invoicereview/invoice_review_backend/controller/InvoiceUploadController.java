
package com.invoicereview.invoice_review_backend.controller;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.invoicereview.invoice_review_backend.dto.response.InvoiceListResponse;
import com.invoicereview.invoice_review_backend.entity.Invoice;
import com.invoicereview.invoice_review_backend.service.InvoiceUploadService;
import com.invoicereview.invoice_review_backend.util.InvoiceMapper;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceUploadController {

    private final InvoiceUploadService invoiceUploadService;

    public InvoiceUploadController(
            InvoiceUploadService invoiceUploadService) {
        this.invoiceUploadService = invoiceUploadService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<InvoiceListResponse> uploadInvoice(
            @RequestParam("file") MultipartFile file) {

        Invoice invoice = invoiceUploadService.uploadInvoice(file);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(InvoiceMapper.toListResponse(invoice));
    }
}
