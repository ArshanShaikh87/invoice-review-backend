
package com.invoicereview.invoice_review_backend.service.impl;

import com.invoicereview.invoice_review_backend.entity.Invoice;
import com.invoicereview.invoice_review_backend.repository.InvoiceRepository;
import com.invoicereview.invoice_review_backend.service.DuplicateDetectionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class DuplicateDetectionServiceImpl implements DuplicateDetectionService {

    private final InvoiceRepository invoiceRepository;

    public DuplicateDetectionServiceImpl(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    @Override
    public Optional<Invoice> findPossibleDuplicate(
            String normalizedVendorIdentity,
            String normalizedInvoiceNumber,
            UUID currentInvoiceId) {

        if (normalizedVendorIdentity == null
                || normalizedVendorIdentity.isBlank()
                || normalizedInvoiceNumber == null
                || normalizedInvoiceNumber.isBlank()) {
            return Optional.empty();
        }

        return invoiceRepository
                .findFirstByNormalizedVendorIdentityAndNormalizedInvoiceNumberAndIdNot(
                        normalizedVendorIdentity,
                        normalizedInvoiceNumber,
                        currentInvoiceId
                );
    }
}
