
package com.invoicereview.invoice_review_backend.entity;

import com.fasterxml.jackson.databind.JsonNode;
import com.invoicereview.invoice_review_backend.enums.DuplicateStatus;
import com.invoicereview.invoice_review_backend.enums.ExtractionStatus;
import com.invoicereview.invoice_review_backend.enums.ReviewStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "invoices")
@Getter
@Setter
@NoArgsConstructor
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // Uploaded file information

    @Column(name = "original_file_name", nullable = false, length = 255)
    private String originalFileName;

    @Column(name = "storage_path", nullable = false, length = 500)
    private String storagePath;

    @Column(name = "file_size_bytes")
    private Long fileSizeBytes;

    @Column(name = "mime_type", length = 100)
    private String mimeType;

    @Column(name = "file_sha256", length = 64)
    private String fileSha256;

    // Vendor information

    @Column(name = "vendor_name", length = 255)
    private String vendorName;

    @Column(name = "vendor_address", columnDefinition = "TEXT")
    private String vendorAddress;

    @Column(name = "vendor_tax_id", length = 100)
    private String vendorTaxId;

    @Column(name = "normalized_vendor_identity", length = 255)
    private String normalizedVendorIdentity;

    // Invoice information

    @Column(name = "invoice_number", length = 150)
    private String invoiceNumber;

    @Column(name = "normalized_invoice_number", length = 150)
    private String normalizedInvoiceNumber;

    @Column(name = "invoice_date")
    private LocalDate invoiceDate;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "po_number", length = 150)
    private String poNumber;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "currency_code", length = 3)
    private String currencyCode;

    // Financial information

    @Column(name = "subtotal", precision = 14, scale = 2)
    private BigDecimal subtotal;

    @Column(name = "tax_total", precision = 14, scale = 2)
    private BigDecimal taxTotal;

    @Column(name = "total_amount", precision = 14, scale = 2)
    private BigDecimal totalAmount;

    // Original AI extraction data

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "extracted_data", columnDefinition = "jsonb")
    private JsonNode extractedData;

    // Processing and review statuses

    @Enumerated(EnumType.STRING)
    @Column(name = "extraction_status", nullable = false, length = 30)
    private ExtractionStatus extractionStatus = ExtractionStatus.UPLOADED;

    @Enumerated(EnumType.STRING)
    @Column(name = "review_status", nullable = false, length = 30)
    private ReviewStatus reviewStatus = ReviewStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "duplicate_status", nullable = false, length = 30)
    private DuplicateStatus duplicateStatus = DuplicateStatus.NOT_CHECKED;

    // Possible duplicate invoice reference

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "matched_invoice_id")
    private Invoice matchedInvoice;

    // Extraction error

    @Column(name = "extraction_error", columnDefinition = "TEXT")
    private String extractionError;

    // Relationships

    @OneToMany(
            mappedBy = "invoice",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<InvoiceLineItem> lineItems = new ArrayList<>();

    @OneToMany(
            mappedBy = "invoice",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<InvoiceReview> reviews = new ArrayList<>();

    @OneToMany(
            mappedBy = "invoice",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<InvoiceFieldCorrection> corrections = new ArrayList<>();

    // Timestamps

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    public void clearLineItems() {
        this.lineItems.clear();
    }

    public void addLineItem(InvoiceLineItem lineItem) {
        lineItem.setInvoice(this);
        this.lineItems.add(lineItem);
    }
}
