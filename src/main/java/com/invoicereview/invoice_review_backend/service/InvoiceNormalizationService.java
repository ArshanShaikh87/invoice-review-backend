
package com.invoicereview.invoice_review_backend.service;

public interface InvoiceNormalizationService {

    String normalizeVendorIdentity(String vendorName, String vendorTaxId);

    String normalizeInvoiceNumber(String invoiceNumber);
}
