
package com.invoicereview.invoice_review_backend.service.impl;

import com.invoicereview.invoice_review_backend.entity.InvoiceLineItem;
import com.invoicereview.invoice_review_backend.repository.InvoiceLineItemRepository;
import com.invoicereview.invoice_review_backend.service.InvoiceLineItemService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class InvoiceLineItemServiceImpl implements InvoiceLineItemService {

    private final InvoiceLineItemRepository invoiceLineItemRepository;

    public InvoiceLineItemServiceImpl(
            InvoiceLineItemRepository invoiceLineItemRepository) {
        this.invoiceLineItemRepository = invoiceLineItemRepository;
    }

    @Override
    public List<InvoiceLineItem> getLineItemsByInvoiceId(UUID invoiceId) {
        return invoiceLineItemRepository.findByInvoiceId(invoiceId);
    }
}
