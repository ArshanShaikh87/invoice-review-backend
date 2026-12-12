
package com.invoicereview.invoice_review_backend.service;

import com.invoicereview.invoice_review_backend.entity.Invoice;

import java.util.List;

public interface InvoiceValidationService {

    List<String> validateInvoice(Invoice invoice);
}
