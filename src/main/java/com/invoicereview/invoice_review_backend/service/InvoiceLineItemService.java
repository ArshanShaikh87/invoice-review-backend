
package com.invoicereview.invoice_review_backend.service;

import com.invoicereview.invoice_review_backend.entity.InvoiceLineItem;

import java.util.List;
import java.util.UUID;

public interface InvoiceLineItemService {

    List<InvoiceLineItem> getLineItemsByInvoiceId(UUID invoiceId);
}
