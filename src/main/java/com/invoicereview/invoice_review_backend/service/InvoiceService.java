
package com.invoicereview.invoice_review_backend.service;

import com.invoicereview.invoice_review_backend.entity.Invoice;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InvoiceService {

    List<Invoice> getAllInvoices();

    Optional<Invoice> getInvoiceById(UUID invoiceId);
}
