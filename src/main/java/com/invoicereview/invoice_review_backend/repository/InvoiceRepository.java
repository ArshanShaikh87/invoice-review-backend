
package com.invoicereview.invoice_review_backend.repository;

import com.invoicereview.invoice_review_backend.entity.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface InvoiceRepository extends JpaRepository<Invoice, UUID> {

    Optional<Invoice> findFirstByNormalizedVendorIdentityAndNormalizedInvoiceNumberAndIdNot(
            String normalizedVendorIdentity,
            String normalizedInvoiceNumber,
            UUID currentInvoiceId
    );
}
