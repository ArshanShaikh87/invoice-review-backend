
package com.invoicereview.invoice_review_backend.repository;

import com.invoicereview.invoice_review_backend.entity.Invoice;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface InvoiceRepository extends JpaRepository<Invoice, UUID> {

    Optional<Invoice> findFirstByNormalizedVendorIdentityAndNormalizedInvoiceNumberAndIdNot(
            String normalizedVendorIdentity,
            String normalizedInvoiceNumber,
            UUID currentInvoiceId
    );

    boolean existsByFileSha256(String fileSha256);

    @EntityGraph(attributePaths = {"lineItems", "matchedInvoice"})
    @Query("SELECT i FROM Invoice i WHERE i.id = :invoiceId")
    Optional<Invoice> findDetailById(@Param("invoiceId") UUID invoiceId);
}
