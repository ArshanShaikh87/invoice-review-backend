
package com.invoicereview.invoice_review_backend.service;

import com.invoicereview.invoice_review_backend.entity.Invoice;

import java.util.Optional;
import java.util.UUID;

public interface DuplicateDetectionService {

    Optional<Invoice> findPossibleDuplicate(
            String normalizedVendorIdentity,
            String normalizedInvoiceNumber,
            UUID currentInvoiceId
    );
}
