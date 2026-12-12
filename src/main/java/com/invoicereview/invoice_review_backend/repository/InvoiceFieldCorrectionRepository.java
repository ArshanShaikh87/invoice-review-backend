
package com.invoicereview.invoice_review_backend.repository;

import com.invoicereview.invoice_review_backend.entity.InvoiceFieldCorrection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface InvoiceFieldCorrectionRepository
        extends JpaRepository<InvoiceFieldCorrection, UUID> {

    List<InvoiceFieldCorrection> findByInvoiceIdOrderByCorrectedAtDesc(UUID invoiceId);
}
