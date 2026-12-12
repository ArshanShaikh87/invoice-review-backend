
package com.invoicereview.invoice_review_backend.service.impl;

import java.io.IOException;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.invoicereview.invoice_review_backend.entity.Invoice;
import com.invoicereview.invoice_review_backend.enums.DuplicateStatus;
import com.invoicereview.invoice_review_backend.enums.ExtractionStatus;
import com.invoicereview.invoice_review_backend.enums.ReviewStatus;
import com.invoicereview.invoice_review_backend.repository.InvoiceRepository;
import com.invoicereview.invoice_review_backend.service.InvoiceUploadService;
import com.invoicereview.invoice_review_backend.storage.SupabaseStorageService;
import com.invoicereview.invoice_review_backend.util.FileHashUtil;
import com.invoicereview.invoice_review_backend.validation.InvoiceFileValidator;

@Service
public class InvoiceUploadServiceImpl implements InvoiceUploadService {

    private final InvoiceRepository invoiceRepository;
    private final SupabaseStorageService storageService;
    private final InvoiceFileValidator fileValidator;

    public InvoiceUploadServiceImpl(
            InvoiceRepository invoiceRepository,
            SupabaseStorageService storageService,
            InvoiceFileValidator fileValidator) {
        this.invoiceRepository = invoiceRepository;
        this.storageService = storageService;
        this.fileValidator = fileValidator;
    }

    @Override
    @Transactional
    public Invoice uploadInvoice(MultipartFile file) {

        String mimeType = fileValidator.validate(file);

        byte[] fileBytes;

        try {
            fileBytes = file.getBytes();
        } catch (IOException exception) {
            throw new IllegalArgumentException(
                    "Unable to read uploaded invoice file",
                    exception
            );
        }

        String fileHash = FileHashUtil.calculateSha256(fileBytes);

        if (invoiceRepository.existsByFileSha256(fileHash)) {
            throw new IllegalStateException(
                    "This exact invoice file has already been uploaded"
            );
        }

        UUID fileId = UUID.randomUUID();

        String extension = switch (mimeType) {
            case "application/pdf" -> "pdf";
            case "image/jpeg" -> "jpg";
            case "image/png" -> "png";
            default -> throw new IllegalArgumentException(
                    "Unsupported file type"
            );
        };

        String storagePath = "invoices/"
                + fileId
                + "."
                + extension;

        storageService.uploadFile(fileBytes, mimeType, storagePath);

        try {
            Invoice invoice = new Invoice();

            invoice.setOriginalFileName(file.getOriginalFilename());
            invoice.setStoragePath(storagePath);
            invoice.setFileSizeBytes(file.getSize());
            invoice.setMimeType(mimeType);
            invoice.setFileSha256(fileHash);

            invoice.setExtractionStatus(ExtractionStatus.UPLOADED);
            invoice.setReviewStatus(ReviewStatus.PENDING);
            invoice.setDuplicateStatus(DuplicateStatus.NOT_CHECKED);

            return invoiceRepository.saveAndFlush(invoice);

        } catch (RuntimeException exception) {

            try {
                storageService.deleteFile(storagePath);
            } catch (RuntimeException cleanupException) {
                exception.addSuppressed(cleanupException);
            }

            throw exception;
        }
    }
}
