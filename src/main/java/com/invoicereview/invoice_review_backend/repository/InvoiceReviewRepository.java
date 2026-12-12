
package com.invoicereview.invoice_review_backend.repository;

import com.invoicereview.invoice_review_backend.entity.InvoiceReview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface InvoiceReviewRepository extends JpaRepository<InvoiceReview, UUID> {

    List<InvoiceReview> findByInvoiceIdOrderByReviewedAtDesc(UUID invoiceId);
}
