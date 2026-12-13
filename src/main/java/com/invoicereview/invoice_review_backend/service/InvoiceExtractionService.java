package com.invoicereview.invoice_review_backend.service;

import com.invoicereview.invoice_review_backend.entity.Invoice;

import java.util.UUID;

public interface InvoiceExtractionService {

    Invoice extractInvoice(UUID invoiceId);
}